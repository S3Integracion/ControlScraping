package interfaz;

import javax.swing.JFrame;

public class Controlador {

	private JFrame frame;

	public Controlador() {
		initialize();
		
	}


	public void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	}

}
