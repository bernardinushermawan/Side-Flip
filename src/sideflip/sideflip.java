package sideflip;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.text.*;
import java.util.*;
import util.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.File;
import java.time.*;
import java.time.format.DateTimeFormatter;

public final class sideflip 
{
	private static void print(JTextPane textpane,String html)
	{
		textpane.setContentType("text/html");
		textpane.setText(html);
	}

	private final Dimension winsize = new Dimension(840,770);
	private final JFrame win = new JFrame();
	private final JPanel game = new JPanel();
	private final JPanel board = new JPanel();
	private final JPanel control = new JPanel();
	private final JPanel control2 = new JPanel();
	private final JTextPane status;
	private final JTextPane pointStatus;
	private final ButtonGroup inputNumPlayer = new ButtonGroup();
	private final JRadioButton input2Player = new JRadioButton("2 Player");
	private final JRadioButton input1Player = new JRadioButton("1 Player");
	private final JRadioButton input0Player = new JRadioButton("0 Player");
	private final JLabel comp1 = new JLabel("Comp 1");
	private final JLabel comp2 = new JLabel("Comp 2");
	private final JCheckBox hashTable1 = new JCheckBox("Hash Table", true);
	private final JCheckBox hashTable2 = new JCheckBox("Hash Table", true);
	private final JCheckBox alphaBeta1 = new JCheckBox("Alpha Beta", true);
	private final JCheckBox alphaBeta2 = new JCheckBox("Alpha Beta", true);
	private final JCheckBox posEval1 = new JCheckBox("Pos Eval", true);
	private final JCheckBox posEval2 = new JCheckBox("Pos Eval", true);
	private final JCheckBox qSearch1 = new JCheckBox("Q Search", true);
	private final JCheckBox qSearch2 = new JCheckBox("Q Search", true);
	private final JTextField inputn = new JTextField(7);
	
	private final int cellwidth = 49;
	private final int cellspacing = 4;
	private final int statusheight = 70;
	private final int boxwidth = cellwidth+cellspacing;
	private final Dimension boxsize = new Dimension(boxwidth, boxwidth);
	private final Dimension cellsize = new Dimension(cellwidth, cellwidth);
	private JPanel[][] cells;
	private JPanel[][] boxes;
	private JLabel[][] labels;
	
	private int n=8;
	private int[] points = new int[3];
	private int[][] boardState;
	private int[] currentMove;
	private int[] bestMove = new int[4];
	private int selX=-1, selY=-1;
	private int turn = 1;
	private final ArrayList<int[]> history = new ArrayList<int[]>();
	private int movep = 0;
	
	private long INF = 1000000000;
	
	private boolean computerOn = false;
	private int computerTurn = -1;
	private int maxdepth = 4;
	
	private boolean[] isHashTable = new boolean[3];
	private boolean[] isAlphaBeta = new boolean[3];
	private boolean[] isPosEval = new boolean[3];
	private boolean[] isQSearch = new boolean[3];

	
	private int hash1;
	private long hash2;
	private int[][][] randH1;
	private long[][][] randH2;
	
	private static int hm1 = 1000003;
	private long[][]H;
	
	private int nodeCount=0;
	
	public sideflip()
	{
		// Make Window //
		win.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		win.setPreferredSize(winsize);
		
		// Make game in a scroll-pane //
		win.add(new JScrollPane(game));
		game.setFocusable(true);
		game.setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.ipadx=7;
		gbc.ipady=7;
		gbc.gridx=1;
		gbc.gridy=1;
		
		// Add Board //
		game.add(board, gbc);
		gbc.gridy++;
		
		// Space //
		control.add(new JLabel("   "),gbc);
		gbc.gridy++;
		
		Font customFont = new Font("Arial", Font.BOLD, 14);
		
		// Add Control //
		control.setLayout(new GridBagLayout());
		{
			GridBagConstraints gbc2 = new GridBagConstraints();
			gbc2.gridx=1;
			gbc2.gridy=1;
			
			// Input number of player //
			input1Player.setFont(customFont);
			input2Player.setFont(customFont);
			input0Player.setFont(customFont);

			control.add(input0Player, gbc2);
			gbc2.gridx++;
			control.add(input1Player, gbc2);
			gbc2.gridx++;
			control.add(input2Player, gbc2);
			gbc2.gridx++;
			
			inputNumPlayer.add(input2Player);
			inputNumPlayer.add(input1Player);
			inputNumPlayer.add(input0Player);
			
			DefaultListener inputPlayerAction= new DefaultListener()
			{
				public void actionPerformed(ActionEvent e) { updateNumPlayer(); }
			};
			input0Player.addActionListener(inputPlayerAction);
			input1Player.addActionListener(inputPlayerAction);
			input2Player.addActionListener(inputPlayerAction);
			input2Player.setSelected(true);
			
			// Space //
			control.add(new JLabel("   "),gbc2);
			gbc2.gridx++;
			
			// Input Board Size //
			JLabel BoardSize = new JLabel("Board Size: ");
			BoardSize.setFont(customFont);
			control.add(BoardSize, gbc2);
			gbc2.gridx++;
			inputn.setText(""+n);
			control.add(inputn, gbc2);
			gbc2.gridx++;
			
			// Space //
			control.add(new JLabel("   "),gbc2);
			gbc2.gridx++;
			
			// Go Button //
			JButton go = new JButton("GO!");
			go.setBackground(Color.decode("#E03F4F"));
			go.setFont(customFont);
			go.setForeground(Color.decode("#FFFAF0"));
			control.add(go, gbc2);
			gbc2.gridx++;
			go.addActionListener(
					new DefaultListener() 
					{
						public void actionPerformed(ActionEvent e) { init(); }
					}
			);
		}
		game.add(control,gbc);
		gbc.gridy++;
		
		// control2 //
		control2.setLayout(new GridBagLayout());
		{
			GridBagConstraints gbc2 = new GridBagConstraints();
			gbc2.gridx=1;
			gbc2.gridy=1;
			
			control2.add(comp1, gbc2);
			gbc2.gridy++;
			control2.add(hashTable1, gbc2);
			gbc2.gridy++;
			control2.add(alphaBeta1, gbc2);
			gbc2.gridy++;
			control2.add(posEval1, gbc2);
			gbc2.gridy++;
			control2.add(qSearch1, gbc2);
			
			gbc2.gridy=1;
			gbc2.gridx++;
			control2.add(new JLabel("        "),gbc2);
			gbc2.gridx++;
			
			control2.add(comp2, gbc2);
			gbc2.gridy++;
			control2.add(hashTable2, gbc2);
			gbc2.gridy++;
			control2.add(alphaBeta2, gbc2);
			gbc2.gridy++;
			control2.add(posEval2, gbc2);
			gbc2.gridy++;
			control2.add(qSearch2, gbc2);
			
			DefaultListener computerSettingAction = new DefaultListener()
			{
				public void actionPerformed(ActionEvent e)
				{
					updateComputerSetting();
				}
			};
			
			hashTable1.addActionListener(computerSettingAction);
			alphaBeta1.addActionListener(computerSettingAction);
			posEval1.addActionListener(computerSettingAction);
			qSearch1.addActionListener(computerSettingAction);
			
			hashTable2.addActionListener(computerSettingAction);
			alphaBeta2.addActionListener(computerSettingAction);
			posEval2.addActionListener(computerSettingAction);
			qSearch2.addActionListener(computerSettingAction);
			
			
			gbc2.gridx++;
			gbc2.gridy=1;
			control2.add(new JLabel("        "),gbc2);
			gbc2.gridx++;	
			
			
			// Undo Button //
			JButton undo = new JButton("Undo");
			undo.setBackground(Color.decode("#547A95"));
			undo.setFont(customFont);
			undo.setForeground(Color.decode("#E8EDF2"));
			control2.add(undo, gbc2);
			gbc2.gridx++;
			undo.addActionListener(
					new DefaultListener()
					{
						public void actionPerformed(ActionEvent e) { undo(); }
					}
			);
			
			// Space //
			control2.add(new JLabel("   "),gbc2);
			gbc2.gridx++;
			
			// Redo Button //
			JButton redo = new JButton("Redo");
			redo.setBackground(Color.decode("#C2A56D"));
			redo.setFont(customFont);
			redo.setForeground(Color.decode("#E8EDF2"));
			control2.add(redo, gbc2);
			redo.addActionListener(
					new DefaultListener()
					{
						public void actionPerformed(ActionEvent e) { redo(); }
					}
			);
			
			// Space //
			gbc2.gridy++;
			control2.add(new JLabel("   "),gbc2);
			gbc2.gridy++;
			gbc2.gridx-=2;
			
			// Save Button //
			JButton save = new JButton("Save");
			save.setBackground(Color.decode("#5C766D"));
			save.setFont(customFont);
			save.setForeground(Color.decode("#E8EDF2"));
			control2.add(save, gbc2);
			gbc2.gridx++;
			save.addActionListener(
					new DefaultListener()
					{
						public void actionPerformed(ActionEvent e) { save(); }
					}
			);
			
			// Space //
			control2.add(new JLabel("   "),gbc2);
			gbc2.gridx++;
			
			// Load Button //
			JButton load = new JButton("Load");
			load.setBackground(Color.decode("#5C4F4A"));
			load.setFont(customFont);
			load.setForeground(Color.decode("#E8EDF2"));
			control2.add(load, gbc2);
			gbc2.gridx++;
			load.addActionListener(
					new DefaultListener()
					{
						public void actionPerformed(ActionEvent e) { load(); }
					}
			);
		}
		game.add(control2,gbc);
		gbc.gridy++;
		
		// Space //
		control2.add(new JLabel("   "),gbc);
		gbc.gridy++;
		
		// Add Point Status //
		pointStatus = new JTextPane();
		pointStatus.setBackground(Color.decode("#2C3947"));
		game.add(pointStatus, gbc);
		gbc.gridy++;
		
		// Add Status //
		status = new JTextPane();
		status.setBackground(null);
		game.add(status, gbc);
		gbc.gridy++;
		
		// Display Window //
		win.pack();
		win.setVisible(true);
		
		// Init //
		init();
		
		// Remove focus on click outside the board and control //
		Toolkit.getDefaultToolkit().addAWTEventListener(
			new AWTEventListener()
			{
				public void eventDispatched(AWTEvent e)
				{
					if( e instanceof MouseEvent && e.getID()==MouseEvent.MOUSE_PRESSED )
					{
						Object src=e.getSource();
						if( src instanceof Component )
						{
							Component component=(Component)src;
							boolean clickboard=board.isAncestorOf(component);
							if( clickboard || control.isAncestorOf(component) ) return;
							game.requestFocus();
						}
					}
				}
			}
		,AWTEvent.MOUSE_EVENT_MASK);
		
		// Make Key Listener //
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(
				new KeyEventDispatcher() 
				{
					public boolean dispatchKeyEvent(KeyEvent e) 
					{
						Component component=e.getComponent();	// usually the currently focused component
						int code=e.getKeyCode();
						int mod=e.getModifiersEx();
						boolean ctrl=0<(mod&KeyEvent.CTRL_DOWN_MASK);
						boolean shift=0<(mod&KeyEvent.SHIFT_DOWN_MASK);
						boolean alt=0<(mod&KeyEvent.ALT_DOWN_MASK);
						String key=(ctrl?"ctrl ":"")+(shift?"shift ":"")+(alt?"alt ":"")+code;
						if( e.getID()==KeyEvent.KEY_PRESSED )
						{
							// Control keys //
							if( key.equals("ctrl 78") ) init();	// initializes on Ctrl+N
							// undo (Ctrl + Z)
							if( key.equals("ctrl 90") ) undo();
							// redo (Ctrl + Y)
							if( key.equals("ctrl 89") ) redo();
							if( control.isAncestorOf(component) )
							{
								if( key.equals("27") ) game.requestFocus();	// to remove focus from form elements
								if( key.equals("10") ) init();	// initalizes on Enter within (control)
								if( ( code==38 || code==40 ) && component instanceof JTextField ) return true;	// gobbles up/down keys in JTextField
								return false;	// do not process key
							}
						}
						return false;
					}
				}
		);
		
	}
	
	private void init()
	{
		// Get board size //
		try { 
			int inputVal=Integer.parseInt(inputn.getText()); 
			if(inputVal>=6 && inputVal%2==0)  { n = inputVal; } 
			else
			{
				inputn.setText(""+n);
				print(status, "<div style='color: red; text-align: center;'>" + 
						"Invalid size! Must be an <b>even number ≥ 6</b>.</div>");
				return;
			}
		} 
		catch(NumberFormatException e) {
			inputn.setText(""+n);
			return;
		}
		
		// Initial game state //
		Random rand = new Random();
		points[1] = 0;
		points[2] = 0;
		turn = 1;
		selX=-1;
		selY=-1;
		history.clear();
		movep=0;
		hash1 = 0;
		hash2 = 0;
		randH1 = new int[n][n][3];
		randH2 = new long[n][n][3];
		H = new long[hm1][4];
		
		nodeCount=0;
				
		// Make Board //
		cells = new JPanel[n][n];
		boxes = new JPanel[n][n];
		labels = new JLabel[n][n];
		boardState = new int[n][n];
		currentMove = new int[13];
		board.removeAll();
		board.setLayout(new GridBagLayout());
		board.setBackground(Color.decode("#BA6A4C"));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.ipadx=2;
		gbc.ipady=2;
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			// Make Board Cell //
			JPanel cell = new JPanel();
			cells[r][c] = cell;
			cell.setMinimumSize(cellsize);
			cell.setPreferredSize(cellsize);
			cell.setBackground(null);
			cell.setLayout(new GridBagLayout());
			labels[r][c] = new JLabel("");
			cells[r][c].add(labels[r][c]);
			JPanel box = new JPanel();
			boxes[r][c] = box;
			box.setPreferredSize(boxsize);
			box.setLayout(new GridBagLayout());
			box.setBorder(new BevelBorder(BevelBorder.LOWERED));
			box.add(cell);
			gbc.gridx=c;
			gbc.gridy=r;
			board.add(box, gbc);
			box.setBackground(Color.decode("#EEE0CC"));
			
			// Make Mouse Listener for Board Cell //
			final int x=c, y=r;
			box.addMouseListener(
					new DefaultListener()
					{
						public void mousePressed(MouseEvent e)
						{
							if(e.getButton()==1)
							{
								handleClick(x,y);
								game.requestFocus();
							}
						}
					}
			);
			
			// initialize random h1 and h2 for each cell
			for(int i=1; i<=2; i++)
			{
				int h1 = rand.nextInt();
				long h2 = rand.nextLong();
				randH1[r][c][i] = h1;
				randH2[r][c][i] = h2;
			}
			randH1[r][c][0] = randH1[r][c][1] ^ randH1[r][c][2];
			randH2[r][c][0] = randH2[r][c][1] ^ randH2[r][c][2];
			
		}
		int boardwidth=board.getPreferredSize().width;
		
		// Resize Status //
		status.setPreferredSize(new Dimension(boardwidth, statusheight));
		
		// Start the game //
		int center = n/2;
		labels[center-1][center-1].setText("<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>");
		placePiece(center-1, center-1, 1);
		
		labels[center-1][center].setText("<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
		placePiece(center, center-1, 2);
		
		labels[center][center-1].setText("<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
		placePiece(center-1, center, 2);
		
		labels[center][center].setText("<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>");
		placePiece(center, center, 1);
		
		updatePoint();
		updateUI();
		print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px;'><b>Ready!</b><br>"
				   +"Choose your piece</div>");
		game.requestFocus(); // to remove focus from form elements
		history.add(new int[13]);
		
		updateComputerSetting();
	}
	
	private void updateUI()
	{
		String turnInfo = turn==1 ? "Player 1 (⨯)" : "Player 2 (●)";
		String html = "<html><div style='font-family: Arial; font-size: 14px; font-weight: bold; width: 200px; color: #F0F0DB'>" +
	                "<table width='100%'>" +
	                "<tr>" + 
	                "<td width='45%' align='center'><b>P1 (⨯):</b> " + points[1] + "</td>" +
	                "<td width='10%' align='center'><b> | </b></td>" +
	                "<td width='45%' align='center'><b>P2 (●):</b> " + points[2] + "</td>" +
	                "</tr>" +
	                "<tr>" +
	                "<td colspan='3' align='center'><font color='#ACBAC4'>Turn: " + turnInfo + "</font></td>" +
	                "</tr>" +
	                "</table></div></html>";
	    
	    print(pointStatus, html);
	    board.revalidate();
	    board.repaint();
	}
	
	private void placePiece(int x, int y, int player)
	{
		boardState[y][x] = player;
		hash1 ^= randH1[y][x][player];
		hash2 ^= randH2[y][x][player];
	}
	
	private void resetPiece(int x, int y)
	{
		int num = boardState[y][x];
		if(num == 0) return;
		hash1 ^= randH1[y][x][num];
		hash2 ^= randH2[y][x][num];
		boardState[y][x]=0;
	}
	
	private void flipPiece(int x, int y, int player)
	{
		boardState[y][x] = player;
		hash1 ^= randH1[y][x][0];
		hash2 ^= randH2[y][x][0];
	}
	
	private void handleClick(int x, int y)
	{
		print(status, " ");
		// Piece is selected //
		if(selX!=-1)
		{
			if(boardState[y][x]==0)
			{
				makeMove(selX, selY, x, y);
				return;
			}
			else if(boardState[y][x]==3-turn)
			{
				print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>"
						+ "Choose empty cell!</div>");
				return;
			}
			else
			{
				selX=x;
				selY=y;
				drawHiglights();
				return;
			}
		}
		
		// Selecting own piece //
		if(boardState[y][x]==turn)
		{
			selX = x;
			selY = y;
			drawHiglights();
			return;
		}
		else
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Choose your own piece!</div>");
			return;
		}
	}
	
	private void makeMove(int x0, int y0, int x, int y)
	{
		int distance = Math.max(Math.abs(x0-x), Math.abs(y0-y));
		if(distance == 0)
		{
			selX=-1;
			selY=-1;
			return;
		}

		if(distance>2)
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>"
					+ "Distance out of range!</div>");
			return;
		}
		
		int oponent = 3-turn;
		int counter = 4;
		int num_oponent=0;
		for(int dr=-1; dr<=1; dr++) for(int dc=-1; dc<=1; dc++)
		{
			if(dr==0 && dc==0) continue;
			int adjX = x+dc;
			int adjY = y+dr;
			if(adjX>=0 && adjX<n && adjY>=0 && adjY<n)
			{
				if(boardState[adjY][adjX]==oponent)
				{
					num_oponent+=1;
					labels[adjY][adjX].setText("");
					labels[adjY][adjX].setText(turn==1 ? "<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>" : "<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
					flipPiece(adjX, adjY, turn);
					currentMove[counter] = turn;
				}
			}
			counter++;
		}
		
		if(distance==2)
		{
			if(num_oponent>0)
			{
				labels[y0][x0].setText("");
				resetPiece(x0,y0);
			}
			else
			{
				print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>"
						+ "You need to flip opponent!</div>");
				return;
			}
		}
		
		labels[y][x].setText(turn==1 ? "<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>" : "<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
		placePiece(x, y, turn);
		
		if(selY != -1)
		{
			boxes[selY][selX].setBackground(Color.decode("#EEE0CC")); // reset highlighted background
		}
		currentMove[0] = x0;
		currentMove[1] = y0;
		currentMove[2] = x;
		currentMove[3] = y;	
		selX=-1;
		selY=-1;
		print(status,"");
		updatePoint();
		if(checkTurnAndEndGame()) return;
		updateUI();
		
		triggerComputerTurn();
	}
	
	private void loadStateUndo(int[] currentState, int prevTurn)
	{
		int prevX = currentState[0];
		int prevY = currentState[1];
		int newX = currentState[2];
		int newY = currentState[3];
		
		labels[prevY][prevX].setText("");
		resetPiece(prevX, prevY);
		labels[prevY][prevX].setText(prevTurn==1 ? "<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>": "<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
		placePiece(prevX, prevY, prevTurn);
		labels[newY][newX].setText("");
		resetPiece(newX, newY);
		
		int counter = 4;
		for(int r=-1; r<=1; r++) for(int c=-1; c<=1; c++)
		{
			int dy = newY+r;
			int dx = newX+c;
			if(r==0 && c==0) continue;
			if(currentState[counter]==0) counter++;
			else 
			{
				labels[dy][dx].setText("");
				labels[dy][dx].setText(3-currentState[counter]==1 ? "<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>": "<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
				flipPiece(dx, dy, 3-currentState[counter]);
				counter++;
			}
			
		}
		turn = prevTurn;
		updatePoint();
		updateUI();
		selX=-1;
		selY=-1;
		board.revalidate();
		board.repaint();
	}
	
	private void loadStateRedo(int[] currentState)
	{
		int prevX = currentState[0];
		int prevY = currentState[1];
		int newX = currentState[2];
		int newY = currentState[3];
		int distance = Math.max(Math.abs(prevX-newX), Math.abs(prevY-newY));
		
		if(distance == 2)
		{
			labels[prevY][prevX].setText("");
			resetPiece(prevX, prevY);
		}
		labels[newY][newX].setText(turn==1 ? "<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>" : "<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
		resetPiece(newX, newY);
		placePiece(newX, newY, turn);
		int counter = 4;
		for(int r=-1; r<=1; r++) for(int c=-1; c<=1; c++)
		{
			int dy = newY+r;
			int dx = newX+c;
			if(r==0 && c==0) continue;
			if(currentState[counter]==0) counter++;
			else 
			{
				labels[dy][dx].setText("");
				labels[dy][dx].setText(currentState[counter]==1 ? "<html><div style='font-size: 42; color: #7B2525;'>✖</div></html>" : "<html><div style='font-size: 42; color: #607456; font-weight: bold;'>●</div></html>");
				flipPiece(dx, dy, currentState[counter]);
				counter++;
			}
			
		}
		turn = currentState[12];
		updatePoint();
		updateUI();
		selX=-1;
		selY=-1;
		board.revalidate();
		board.repaint();
	}
	
	private boolean checkTurnAndEndGame()
	{
		boolean flag;
		if(hasPiece(3-turn))
		{
			if(hasValidMove(3-turn))
			{
				if(computerOn) computerTurn = 3-turn;
				turn = 3-turn;
				flag = false;
			}
			else if(hasValidMove(turn))
			{
				String turnInfo = turn==1 ? "Player 2 (●)" : "Player 1 (⨯)";			
				print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>"
						+ turnInfo + " doesn't have valid move!</div>");
				flag = false;
			}
			else
			{
				endGame();
				flag = true;
			}
		}
		
		else
		{
			endGame();
			flag = true;
		}
		currentMove[12] = turn;
		while(movep<history.size()-1)
		{
			history.remove(history.size()-1);
		}
		history.add(currentMove);
		currentMove = new int[13];
		movep++;
		
		return flag;
	}
	
	private boolean hasValidMove(int currentPlayer)
	{
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(boardState[r][c]==currentPlayer)
			{
				for(int dr=-2; dr<=2; dr++) for(int dc=-2; dc<=2; dc++)
				{
					int nr = r+dr;
					int nc = c+dc;
					if(nr>=0 && nr<n && nc>=0 && nc<n)
					{
						if(boardState[nr][nc]==0) return true;
					}
				}
			}
		}
		return false;
	}
	
	private boolean hasPiece(int currentPlayer)
	{
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(boardState[r][c]==currentPlayer)
			{
				return true;
			}
		}
		return false;
	}
	
	private void endGame()
	{
		updateUI();
		
		if(points[1]>points[2])
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #FF0066;'>"
					+ "Player 1 (⨯) wins the game!!!</div>");
		}
		else if(points[1]<points[2])
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #FF0066;'>"
					+ "Player 2 (●) wins the game!!!</div>");
		}
		else
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #FF0066;'>"
					+ "Tie</div>");
		}
	}
	
	private void updatePoint()
	{
		points[1] = 0;
		points[2] = 0;
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(boardState[r][c]==1) points[1]+=1;
			else if (boardState[r][c]==2) points[2]+=1;
		}
	}
	
	private void undo()
	{
		if(movep>0)
		{
			int prevTurn;
			int prevMovep = movep-1;
			if(prevMovep==0) prevTurn=1;
			else prevTurn=history.get(prevMovep)[12];
			loadStateUndo(history.get(movep), prevTurn);
			movep--;
			print(status, "");
		}
		else
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Nothing to undo!</div>");
		}
	}
	
	private void redo()
	{
		if(movep<history.size()-1)
		{
			movep++;
			loadStateRedo(history.get(movep));
			print(status,"");
		}
		else
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Nothing to redo!</div>");

		}
	}
	
	private void save()
	{
		String text = "";
		for(int[] h : history)
		{
			for(int i=0; i<h.length; i++) {
				text = text + String.valueOf(h[i]) + ",";
			}
			text = text + " ";
		}
		text = text + String.valueOf(n) + " " + String.valueOf(movep);
		
		LocalDateTime now = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm");
		String name = "Side Flip " + now.format(formatter) + ".txt";
		
		try
		{
			Files.writeString(Path.of(name), text);
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Game saved successfully!</div>");
		}
		catch (IOException e)
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Error!</div>");
		}
	}
	
	private void load()
	{
		// This tells your OS to literally open its native File Explorer window
		FileDialog fileDialog = new FileDialog(win, "Load Saved Game", FileDialog.LOAD);
		fileDialog.setFile("*.txt"); // Filter to show .txt files
		fileDialog.setVisible(true); // Opens the window and pauses code until user picks a file
		
		// Get the folder and file name the user chose
		String directory = fileDialog.getDirectory();
		String filename = fileDialog.getFile();
		
		// If the user clicked "Cancel" or closed the Explorer window, do nothing
		if (directory == null || filename == null)
		{
			return;
		}
		
		// Combine the directory and filename into a full File path
		File selectedFile = new File(directory, filename);
		
		try
		{
			String content = Files.readString(selectedFile.toPath());
			String[] stringArray = content.split(" ");
			this.n = Integer.parseInt(stringArray[stringArray.length-2]);
			inputn.setText(""+n);
			init();
			this.movep = Integer.parseInt(stringArray[stringArray.length-1]);
			
			for(int i=1; i<stringArray.length-2; i++)
			{
				// changing from String to int[]
				String[] moveArray = stringArray[i].split(",");
				int[] numbers = new int[13];
				for(int j=0; j<13; j++)
				{
					numbers[j] = Integer.parseInt(moveArray[j]);
				}
				history.add(numbers);
			}
			
			for(int i=1; i<=movep && i<history.size(); i++)
			{
				loadStateRedo(history.get(i));
			}
			
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Game loaded successfully!</div>");			
		}
		catch (IOException e)
		{
			print(status,"<div style='text-align: center; font-family: Arial; font-size: 14px; font-weight: bold; color: #7B2525;'>Error!</div>");			
		}
	}
	
	private void drawHiglights()
	{
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(r==selY && c==selX)
			{
				boxes[r][c].setBackground(Color.decode("#BA6A4C"));
			}
			else
			{
				boxes[r][c].setBackground(Color.decode("#EEE0CC"));
			}
		}
	}
	
	private void updateNumPlayer()
	{
		if(input1Player.isSelected()) 
		{
			computerOn = false;
			computerTurn = turn;
			triggerComputerTurn();
		}
		if(input2Player.isSelected())
		{
			computerOn = false;
			computerTurn = -1;
		}
		if(input0Player.isSelected())
		{
			computerOn = true;
			computerTurn = turn;
			triggerComputerTurn();
		}
	}
	
	private void updateComputerSetting()
	{
		isHashTable[1] = hashTable1.isSelected();
		isAlphaBeta[1] = alphaBeta1.isSelected();
		isPosEval[1] = posEval1.isSelected();
		isQSearch[1] = qSearch1.isSelected();
		
		isHashTable[2] = hashTable2.isSelected();
		isAlphaBeta[2] = alphaBeta2.isSelected();
		isPosEval[2] = posEval2.isSelected();
		isQSearch[2] = qSearch2.isSelected();
	}
	
	private void triggerComputerTurn()
	{
		if(turn!=computerTurn) return;
		
		// Do time-consuming computation //
		new SwingWorker<Void,String>()
		{
			public Void doInBackground()
			{
				try 
				{ 
					long startTime = System.nanoTime();

					long v = eval(maxdepth, -INF-1, INF+1);

					long endTime = System.nanoTime();

					double timeTaken = (endTime - startTime) / 1_000_000.0;

					System.out.println("Computer " + computerTurn);
					System.out.println("Best Move: " + Arrays.toString(bestMove));
					System.out.println("Evaluation: " + v);
					System.out.println("Nodes Explored: " + nodeCount);
					System.out.printf("Time Taken: %.3f ms%n", timeTaken);
					System.out.println("------------------------");

					nodeCount = 0;
				} 
				catch(Exception e) { }
				return null;
			}	
			public void done()
			{
				try { Thread.sleep(500); } catch(Exception e) {}
				makeMove(bestMove[0], bestMove[1], bestMove[2], bestMove[3]); 
			}
		}.execute();
		
		return;
	}
	
	
	private int evalpos()
	{
		int currentP = 0;
		int opponentP = 0;
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(boardState[r][c]==0) continue;
			if(boardState[r][c]==turn) currentP++;
			else opponentP++;
		}
		int pieceDiff = currentP-opponentP;
		
		int[] best2Moves = getBest2Moves();
		
		
		return pieceDiff * 100 + best2Moves[0] - best2Moves[1];
	}
	
	private int[] countAdjPieces(int x, int y)
	{
		int current = 0;
		int opponent = 0;
		int[] adjPieces = new int[2];
		for(int dr=-1; dr<=1; dr++) for(int dc=-1; dc<=1; dc++)
		{
			if(dr==0 && dc==0) continue;
			int nr = y+dr;
			int nc = x+dc;
			
			if(nr<0 || nr>n-1 || nc<0 || nc>n-1) continue;
			if(boardState[nr][nc]==3-turn) opponent++;
			else if(boardState[nr][nc]==turn) current++;
		}
		adjPieces[0] = current;
		adjPieces[1] = opponent;
		return adjPieces;
	}
	
	private int[] getBest2Moves()
	{
		int best1 = 0;
		int best2 = 0;
		int[] adjPieces = new int[2];
		int[] best2Moves = new int[2];
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(boardState[r][c]==0)
			{
				adjPieces = countAdjPieces(c, r);
				if(adjPieces[0]==0 || adjPieces[1]==0) continue;
				int total = adjPieces[0]+adjPieces[1];
				if(total>best1)
				{
					best2 = best1;
					best1 = total;
					continue;
				}
				if(total>best2) best2 = total;
			}
			
		}
		best2Moves[0] = best1;
		best2Moves[1] = best2;
		return best2Moves;
	}
	
	private void simulateMove(int[] move) 
	{
		int x0 = move[0];
		int y0 = move[1];
		int x = move[2];
		int y = move[3];
		
		int distance = Math.max(Math.abs(x0-x), Math.abs(y0-y));
		
		if(distance==2) resetPiece(x0, y0);
		placePiece(x, y, turn);
		
		int oponent = 3-turn;
		int counter = 4;
		for(int dr=-1; dr<=1; dr++) for(int dc=-1; dc<=1; dc++)
		{
			if(dr==0 && dc==0) continue;
			int adjX = x+dc;
			int adjY = y+dr;
			if(adjX>=0 && adjX<n && adjY>=0 && adjY<n)
			{
				if(boardState[adjY][adjX]==oponent)
				{
					flipPiece(adjX, adjY, turn);
					move[counter] = turn;
				}
			}
			counter++;
		}

		move[12] = turn;
		
		if(hasValidMove(3-turn)) turn = 3-turn;
		
	}
	
	private void simulateUndo(int[] move)
	{
		int prevX = move[0];
		int prevY = move[1];
		int newX = move[2];
		int newY = move[3];
		int prevTurn = move[12];
		
		resetPiece(prevX, prevY);
		placePiece(prevX, prevY, prevTurn);
		resetPiece(newX, newY);
		
		int counter = 4;
		for(int r=-1; r<=1; r++) for(int c=-1; c<=1; c++)
		{
			int dy = newY+r;
			int dx = newX+c;
			if(r==0 && c==0) continue;
			if(move[counter]==0) counter++;
			else 
			{
				flipPiece(dx, dy, 3-move[counter]);
				counter++;
			}
			
		}
		turn = prevTurn;
	}
	
	private long eval(int depth, long a, long b)
	{
		if(!isAlphaBeta[computerTurn])
		{
			a = -INF-1;
			b = INF+1;
		}
		
		int PlayerPoint = 0;
		int OpponentPoint = 0;
		ArrayList<int[]> possibleMove = new ArrayList<int[]>();
		
		int hv1 = (hash1*21+depth)*3+turn;
		long hv2 = (hash2*21+depth)*3+turn;
		
		int index = Math.abs(hv1%hm1);
		
	    long originalA = a;
	    long originalB = b;
		
		if(isHashTable[computerTurn] && depth<maxdepth && H[index][0]==hv2)
		{
			long storedA = H[index][1];
	        long storedB = H[index][2];
	        long storedValue = H[index][3];

	        // The previous evaluation was exact
	        if(storedValue > storedA && storedValue < storedB)
	            return storedValue;

	        // Upper bound: enough to return alpha
	        if(isAlphaBeta[computerTurn] && storedValue <= storedA && storedValue <= a)
	            return a;

	        // Lower bound: enough to return beta
	        if(isAlphaBeta[computerTurn] && storedValue >= storedB && storedValue >= b)
	            return b;
		}
		
		nodeCount++;
		
		// LOOKING FOR POSSIBLE MOVE
		for(int r=0; r<n; r++) for(int c=0; c<n; c++)
		{
			if(boardState[r][c]==turn)
			{
				PlayerPoint++;
				for(int dr=-2; dr<=2; dr++) for(int dc=-2; dc<=2; dc++)
				{
					if(dr==0 && dc==0) continue;
					int nr = r+dr;
					int nc = c+dc;
					if(nr>=0 && nr<n && nc>=0 && nc<n && boardState[nr][nc]==0)
					{
						int distance = Math.max(Math.abs(dr), Math.abs(dc));
						if(distance==2)
						{
							int num_oponent=0;
							for(int dr2=-1; dr2<=1; dr2++) for(int dc2=-1; dc2<=1; dc2++)
							{
								if(dr2==0 && dc2==0) continue;
								int nr2 = nr+dr2;
								int nc2 = nc+dc2;
								if(nr2>=0 && nr2<n && nc2>=0 && nc2<n && boardState[nr2][nc2]==3-turn)
								{
									num_oponent++;
								}
							}
							if(num_oponent==0) continue;
						}
						int[] move = new int[13];
						move[0] = c;
						move[1] = r;
						move[2] = nc;
						move[3] = nr;
						

						if(distance==1) possibleMove.add(0, move);
						else possibleMove.add(move);
					}
				}
			}
			else if(boardState[r][c]==3-turn)
			{
				OpponentPoint++;
			}
		}
		
		// CHECK IF WIN OR LOOSE
		if(PlayerPoint==0) return -n*n*100;
		if(OpponentPoint==0) return n*n*100;
		if(PlayerPoint+OpponentPoint==n*n)
		{
			if(PlayerPoint>OpponentPoint) return evalpos();
			else if(OpponentPoint>PlayerPoint) return -evalpos();
			else return 0;
		}
		
		// SIMULATE ALL THE POSSIBLE MOVE
		if(depth==0) return evalpos();
		long high = a;
		
		for(int[] m: possibleMove)
		{
			int turnBeforeMove = turn;
			long v;
			
			simulateMove(m);
			if(turn == turnBeforeMove) v = eval(depth-1, high, b);
			else v = -eval(depth-1, -b, -high);
			simulateUndo(m);
			
			if(depth==0) { System.out.println(Arrays.toString(m)+": "+v+" "); }
			if(v>high)
			{
				high = v;
				if(depth==maxdepth)
				{
					bestMove[0] = m[0];
					bestMove[1] = m[1];
					bestMove[2] = m[2];
					bestMove[3] = m[3];
				}
			}
			
			if(isAlphaBeta[computerTurn] && high>=b)
			{
				high = b;
				break;
			}
		}
		
		if(isHashTable[computerTurn]) 
		{
		    H[index][0] = hv2;
		    H[index][1] = originalA;
		    H[index][2] = originalB;
		    H[index][3] = high;
		}
		
		return high;
	}
	
	public static void main(String[] args)
	{
		SwingUtilities.invokeLater(
				new Runnable() { public void run() {new sideflip();} } 
		);
	}
}
