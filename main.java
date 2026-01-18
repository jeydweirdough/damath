package Java_Gui;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
public class CheckBoard extends JPanel implements MouseListener, ActionListener {
private static final int SIZE = 8;
private static final int sizeOfSquare = 50; // 50X8 = 400
private boolean dragging = false;
private int jumpRow, jumpCol, pick=0;
private double a, b, ans;
private int[][] board = {{0, 1, 0, 1, 0, 1, 0, 1},
{1, 0, 1, 0, 1, 0, 1, 0},
{0, 1, 0, 1, 0, 1, 0, 1},
{0, 0, 0, 0, 0, 0, 0, 0},
{0, 0, 0, 0, 0, 0, 0, 0},
{-1, 0, -1, 0, -1, 0, -1, 0},
{0, -1, 0, -1, 0, -1, 0, -1},
{-1, 0, -1, 0, -1, 0, -1, 0}};
String[][] operations = new String[][]{
{"", "x", "", "/", "", "-", "", "+"},
{"/", "", "x", "", "+", "", "-", ""},
{"", "-", "", "+", "", "x", "", "/"},
{"+", "", "-", "", "/", "", "x", ""},
{"", "x", "", "/", "", "+", "", "-"},
{"/", "", "x", "", "+", "", "-", ""},
{"", "-", "", "+", "", "x", "", "/"},
{"+", "", "-", "", "/", "", "x", ""}
};
private String[][] text = {
{"", "2", "", "-5", "", "8", "", "-11"},
{"-7", "", "10", "", "-3", "", "0", ""},
{"", "4", "", "-1","", "6", "", "-9"},
{"", "", "", "", "", "", "", ""},
{"", "", "", "", "", "", "", ""},
{"-9", "", "6", "", "1", "", "4", ""},
{"", "0", "", "-3", "", "10", "", "-7"},
{"-11", "", "8", "", "-5", "", "2", ""}
};
private int turn = 1;
private boolean selected = false;
private int selectedRow, selectedCol;
public CheckBoard() {
setPreferredSize(new Dimension(400, 400));
addMouseListener(this);
Timer t = new Timer(5, this);
t.start();
}
public void paintComponent(Graphics g) {
super.paintComponent(g);
for (int row = 0; row < 8; row++) {
for (int col = 0; col < 8; col++) {
if ((row + col) % 2 == 0) {
// g.setColor(Color.WHITE);
// } else {
g.setColor(Color.BLACK);
// }
g.fillRect(col*50, row*50, 50, 50);
}
//Board
int xValue = col * sizeOfSquare;
int yValue = row * sizeOfSquare;
Color color = (row + col) % 2 == 0 ? Color.black : Color.white;
g.setColor(color);
g.fillRect(xValue, yValue, sizeOfSquare, sizeOfSquare);
String mathematicOperation = operations[row][col];
if (!mathematicOperation.equals("")) {
g.setColor(Color.BLACK);
Font font = new Font("Arial", Font.BOLD, 20);
g.setFont(font);
FontMetrics fontMetrics = g.getFontMetrics();
int stringWidth = fontMetrics.stringWidth(mathematicOperation);
int stringHeight = fontMetrics.getAscent();
g.drawString(mathematicOperation, xValue + (sizeOfSquare - stringWidth) / 2, yValue + (sizeOfSquare + stringHeight) / 2);
}
//SELECT
if (selectedRow == row && selectedCol == col && selected) {
Graphics2D g2 =(Graphics2D)g;
g2.setStroke(new BasicStroke(4));
g2.setColor(Color.green);
g2.drawRect(col*50, row*50, 49, 49);
}
//chips
if (board[row][col] == 1) {
g.setColor(Color.RED);
g.fillOval(col*51, row*51, 40, 40);
if (text[row][col] != null) {
g.setColor(Color.WHITE);
g.drawString(text[row][col], col*50+15, row*50+30);
}
} else if (board[row][col] == -1) {
g.setColor(Color.BLUE);
g.fillOval(col*51, row*51, 40, 40);
if (text[row][col] != null) {
g.setColor(Color.WHITE);
g.drawString(text[row][col], col*50+15, row*50+30);
}
}
}
}
repaint();
}
public void mouseClicked(MouseEvent e) {
int row = e.getY() / 50;
int col = e.getX() / 50;
if (board[row][col] * turn > 0) {
selected = true;
selectedRow = row;
selectedCol = col;
repaint(selectedCol*50, selectedRow*50, 50, 50);
} else if (selected && board[row][col] == 0) {
if (!text[row][col].isBlank()) {
a = Double.parseDouble(text[selectedRow][selectedCol]);
switch(operations[row][col]) {
case "+"-> ans = a+b;
case "-"-> ans = a-b;
case "/"-> ans = a/b;
case "x"-> ans = a*b;
}
String d = (pick<1)? "RED" : "BLUE";
System.out.println(d +"\n"+a+ " " + operations[row][col] +" "+b+" = "+ans);}
if (isValidMove(selectedRow, selectedCol, row, col)) {
board[row][col] = board[selectedRow][selectedCol];
board[selectedRow][selectedCol] = 0;
turn *= -1;
text[row][col] = (board[row][col] == 0) ? "0" :text[selectedRow][selectedCol];
if(board[row][col]!=0)
b = Double.parseDouble(text[row][col]);
Graphics g = getGraphics();
Color color = (pick==0)? Color.BLUE : Color.RED;
super.setBackground(color);
if(pick<1)pick++;
else pick=0;
//String name follows
//System.out.print(text[selectedRow+25][selectedCol+25]);
}
selected = false;
repaint(selectedCol*50, selectedRow*50, 50, 50);
repaint(col*50, row*50, 50, 50);
} else if (selected && board[row][col] * turn > 0 && e.getButton() == MouseEvent.BUTTON1) {
dragging = true;
} else if (dragging && e.getButton() == MouseEvent.NOBUTTON) {
selectedRow = e.getY() / 50;
selectedCol = e.getX() / 50;
repaint();
} else if (dragging && e.getButton() == MouseEvent.BUTTON1) {
dragging = false;
}
}
public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
int piece = board[fromRow][fromCol];
int dx = toCol - fromCol;
int dy = toRow - fromRow;
if (Math.abs(dx) != Math.abs(dy)) return false;
if (piece == 1 && dy < 0) return false;
if (piece == -1 && dy > 0) return false;
if (Math.abs(dx) == 1 && Math.abs(dy) == 1) return true; // normal move
jumpRow = fromRow + dy/2;
jumpCol = fromCol + dx/2;
//System.out.print(jumpRow +" " +jumpCol);
if (board[jumpRow][jumpCol]*piece < 0 && board[toRow][toCol] == 0) {
board[jumpRow][jumpCol] = 0;
return true; // jump or kain
}
return false;
}
public void mousePressed(MouseEvent e) {}
public void mouseReleased(MouseEvent e) {}
public void mouseEntered(MouseEvent e) {}
public void mouseExited(MouseEvent e) {}
//main method
public static void main(String[] args) {
JFrame frame = new JFrame("Damath Board");
frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
CheckBoard board = new CheckBoard();
board.setBounds(100, 100, 400, 400);
frame.setSize(515, 535);
//frame.setLocationRelativeTo(null);
frame.add(board);
frame.setVisible(true);
}
@Override
public void actionPerformed(ActionEvent e) {
// TODO Auto-generated method stub
}
}