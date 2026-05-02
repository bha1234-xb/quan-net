package UI;

import javax.swing.*;
import java.awt.*;

public class Style {

	public static void styleButtonRed(JButton btn){

	    Color normal = new Color(200,0,0);   
	    Color hover = new Color(255,60,60);  
	    Color press = new Color(150,0,0);    

	    btn.setBackground(normal);
	    btn.setForeground(Color.WHITE);
	    btn.setFocusPainted(false);
	    btn.setBorderPainted(false);
	    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

	    // hover + click effect
	    btn.addMouseListener(new java.awt.event.MouseAdapter() {

	        public void mouseEntered(java.awt.event.MouseEvent e) {
	            btn.setBackground(hover);
	        }

	        public void mouseExited(java.awt.event.MouseEvent e) {
	            btn.setBackground(normal);
	        }

	        public void mousePressed(java.awt.event.MouseEvent e) {
	            btn.setBackground(press);
	        }

	        public void mouseReleased(java.awt.event.MouseEvent e) {
	            btn.setBackground(hover);
	        }
	    });
	}
}