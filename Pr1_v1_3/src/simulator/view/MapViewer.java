package simulator.view;

import simulator.model.Animal;
import simulator.model.AnimalInfo;
import simulator.model.MapInfo;
import simulator.model.State; 

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

//import javax.smartcardio.CardTerminals.State;



@SuppressWarnings("serial")
public class MapViewer extends AbstractMapViewer {

	
	
	private int width, height,rows, cols, rWidth,rHeight;
	volatile private Collection<AnimalInfo> objs;
	volatile private Double time;
	
	private State currState;
	private boolean showHelp;


	
	private static class SpeciesInfo {
		private Integer count;
		private Color color;

		SpeciesInfo(Color color) {
			count = 0;
			this.color = color;
		}
	}

	private Map<String, SpeciesInfo> kindsInfo = new LinkedHashMap<>();

	
	private Font textFont = new Font("Arial", Font.BOLD, 12);



	public MapViewer() {
		initGUI();
	}

	private void initGUI() {
		this.objs= new ArrayList<>();
		this.time=0.0;
		this.currState=null;
		this.showHelp=true;
		
		setFocusable(true);

		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				switch (e.getKeyChar()) {
				case 'h':
					showHelp = !showHelp;
					repaint();
					break;
				case 's':
					if(currState==null) {
						currState=State.values()[0];
					}else {
						int nextOrdinal= currState.ordinal()+1;
					currState=(nextOrdinal <State.values().length)?State.values()[nextOrdinal]:null;
					}
					break;
				
				}	
					
					repaint();
			
			}

		});

		addMouseListener(new MouseAdapter() {

			@Override
			public void mouseEntered(MouseEvent e) {
				// Esto es necesario para capturar las teclas cuando el ratón está sobre este
				// componente.
				//
				// This is needed to capture keystroke when the mouse is over this component. 
				//
				requestFocus(); 
			}
		});

		
		currState = null;
		showHelp = true;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics2D gr = (Graphics2D) g;
		gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		gr.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		// Cambiar el font para dibujar texto.
		
		g.setFont(textFont);

		// Dibujar fondo blanco.
		
		gr.setColor(Color.WHITE);
	//	gr.clearRect(0, 0, width, height);
		gr.fillRect(0, 0, getWidth(), getHeight());

		// Dibujar los animales, el tiempo, informacion sobre los especie, etc.
		
		if (objs != null)
			drawObjects(gr, objs, time);
		
		//Mostrar texto de ayuda si showHelp es true
		if(showHelp) {
			gr.setColor(Color.RED);
			gr.drawString("h: toggle help", 10,20);
			gr.drawString("s: show animals of a specific state", 10,35);
		}

	}

/*	private boolean visible(AnimalInfo a) {
		boolean result = currState == null || a.getState()== currState;
		
		return result;
	}*/

	private void drawObjects(Graphics2D g, Collection<AnimalInfo> animals, Double time) {

		if(cols >0 && rows >0) {
			g.setColor(new Color(230,230,230));
		//	g.setStroke(new BasicStroke(1f));
		
		
		for(int i=1; i< cols; i++) {
			g.drawLine(i* rWidth, 0, i * rWidth, height);
		}
		for(int j=1; j<rows; j++) {
			g.drawLine(0, j* rHeight, width, j*rHeight);
		}
		
		//Resetea contadores de especies
		for(SpeciesInfo si: kindsInfo.values()) {
			si.count=0;
		}
		}
		
		// dibuja animal
		
		for (AnimalInfo a : animals) {
			String gCode=a.getGeneticCode();
			
			if(!kindsInfo.containsKey(gCode)) {
				kindsInfo.put(gCode,  new SpeciesInfo(ViewUtils.getColor(gCode)));
			}
			
		if(currState== null || a.getState()==currState) {
			kindsInfo.get(gCode).count++;
			
			g.setColor(kindsInfo.get(gCode).color);
			int size= (int) Math.round(a.getAge())+4;
			int x= (int) a.getPosition().getX()- size/2;
			int y= (int) a.getPosition().getY()-size/2;
			g.fillRoundRect(x, y, size, size, 3, 3);
			
		}
		}
			
			
		/*	
			SpeciesInfo speciesInfo = kindsInfo.get(a.getGeneticCode());

			if(speciesInfo== null) {
				Color color;
				if(a.getGeneticCode().equals("Wolf")) {
					color = new Color(0,51,102);
				}else if(a.getGeneticCode().equals("Sheep")) {
					color= new Color(188,110,50);
				}else {
					color=Color.GRAY;
				}
				speciesInfo=new SpeciesInfo(color);
				kindsInfo.put(a.getGeneticCode(), speciesInfo);
			
		}
			speciesInfo.count++;
			
			g.setColor(speciesInfo.color);
			int size= (int) Math.round(a.getAge())+4;
			int x= (int) a.getPosition().getX()- size/2;
			int y= (int) a.getPosition().getY()-size/2;
			g.fillRoundRect(x, y, size, size, 3, 3);
		}
		*/
		int x=10;
		int y=height-15;
		
		FontMetrics fm = g.getFontMetrics();
		int rectHeight=fm.getAscent()+fm.getDescent();
		
		//ESTADO
		
		if(currState != null) {
			g.setColor(Color.BLUE);
			drawStringWithRect(g,x,y,"State: "+ currState);
			y-=rectHeight;
		}
		
		//TIEMPO
		
		g.setColor(Color.MAGENTA);
		drawStringWithRect(g, x,y,String.format("Time: %.3f",time));	
		y-=rectHeight;

		
	//ESPECIES
		for(Entry<String, SpeciesInfo> e: kindsInfo.entrySet()) {
				g.setColor(e.getValue().color);
				String text= String.format("%-7s: %d", e.getKey(), e.getValue().count);
				drawStringWithRect(g,x,y,text);
				y-=rectHeight;
			
		}
		
		

		
	}

	// Un método que dibujar un texto con un rectángulo.
	//
	// A method for drawing a text with a rectangular border.
	//
	void drawStringWithRect(Graphics2D g, int x, int y, String s) {
		FontMetrics fm=g.getFontMetrics();
		Rectangle2D rect = fm.getStringBounds(s, g);
		g.drawString(s, x, y);
		g.drawRect(x - 2, y - fm.getAscent(), (int) rect.getWidth() + 4, fm.getAscent()+ fm.getDescent());
		
	}

	@Override
	public void update(List<AnimalInfo> objs, Double time) {
		this.objs=objs;
		this.time=time;
		repaint();
	}

	@Override
	public void reset(double time, MapInfo map, List<AnimalInfo> animals) {
		this.width=map.getWidth();
		this.height=map.getHeight();
		this.cols=map.getCols();
		this.rows=map.getRows();
		this.rWidth=map.getRegionWidth();
		this.rHeight=map.getRegionHeight();
		
		
		setPreferredSize(new Dimension(map.getWidth(), map.getHeight()));
		update(animals, time);
	}

}

