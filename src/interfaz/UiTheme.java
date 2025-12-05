package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.util.Map;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

/**
 * Paleta y helpers sencillos para darle un aspecto consistente a la interfaz Swing.
 */
public final class UiTheme {

	public static final Color BACKGROUND = new Color(14, 21, 32);
	public static final Color PANEL = new Color(24, 32, 46);
	public static final Color CARD = new Color(30, 40, 56);
	public static final Color STROKE = new Color(60, 78, 102);
	public static final Color ACCENT = new Color(86, 196, 173);
	public static final Color ACCENT_DARK = new Color(66, 156, 140);
	public static final Color TEXT = new Color(230, 236, 244);
	public static final Color MUTED = new Color(170, 182, 200);
	public static final Color DANGER = new Color(225, 99, 99);

	private UiTheme() {
	}

	public static JPanel gradientPanel() {
		return new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				GradientPaint paint = new GradientPaint(0, 0, BACKGROUND, 0, getHeight(), PANEL);
				g2.setPaint(paint);
				g2.fillRect(0, 0, getWidth(), getHeight());
				g2.dispose();
			}
		};
	}

	public static Border cardBorder() {
		return BorderFactory.createCompoundBorder(BorderFactory.createStrokeBorder(new BasicStroke(1.2f), STROKE),
				BorderFactory.createEmptyBorder(12, 12, 12, 12));
	}

	public static void styleButton(JButton button) {
		button.setBackground(ACCENT);
		button.setForeground(BACKGROUND);
		button.setBorder(BorderFactory.createLineBorder(ACCENT_DARK, 1, true));
		button.setFocusPainted(false);
		button.setOpaque(true);
		button.setFont(button.getFont().deriveFont(button.getFont().getStyle() | java.awt.Font.BOLD));
	}

	public static void styleSecondaryButton(JButton button) {
		button.setBackground(CARD);
		button.setForeground(TEXT);
		button.setBorder(BorderFactory.createLineBorder(ACCENT_DARK, 1, true));
		button.setFocusPainted(false);
		button.setOpaque(true);
	}

	public static void styleField(JTextComponent field) {
		field.setBackground(PANEL);
		field.setForeground(TEXT);
		field.setCaretColor(ACCENT);
		field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(STROKE, 1, true),
				BorderFactory.createEmptyBorder(6, 8, 6, 8)));
	}

	public static void styleCheckBox(AbstractButton checkBox) {
		checkBox.setForeground(TEXT);
		checkBox.setOpaque(false);
	}

	public static void styleSpinner(javax.swing.JSpinner spinner) {
		spinner.setBorder(BorderFactory.createLineBorder(STROKE, 1, true));
		spinner.setBackground(PANEL);
		if (spinner.getEditor() instanceof javax.swing.JSpinner.DefaultEditor editor) {
			editor.getTextField().setBackground(PANEL);
			editor.getTextField().setForeground(TEXT);
			editor.getTextField().setCaretColor(ACCENT);
			editor.getTextField().setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		}
	}

	public static void styleTable(JTable table) {
		table.setBackground(CARD);
		table.setForeground(TEXT);
		table.setGridColor(STROKE);
		table.setSelectionBackground(ACCENT_DARK);
		table.setSelectionForeground(BACKGROUND);
		table.setShowVerticalLines(false);
		if (table.getTableHeader() != null) {
			table.getTableHeader().setBackground(ACCENT);
			table.getTableHeader().setForeground(BACKGROUND);
			table.getTableHeader().setOpaque(true);
			table.getTableHeader().setReorderingAllowed(false);
			table.getTableHeader()
					.setFont(table.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD, 12f));
		}
	}

	public static void styleScrollPane(JScrollPane scrollPane) {
		scrollPane.setBorder(BorderFactory.createLineBorder(STROKE, 1, true));
		JViewport viewport = scrollPane.getViewport();
		if (viewport != null) {
			viewport.setBackground(CARD);
		}
		scrollPane.getVerticalScrollBar().setUnitIncrement(12);
	}

	public static void setMuted(JComponent component) {
		component.setForeground(MUTED);
	}

	public static void emphasize(JComponent component) {
		Map<java.awt.font.TextAttribute, Object> attrs = (Map<TextAttribute, Object>) component.getFont()
				.getAttributes();
		attrs.put(TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD);
		component.setFont(component.getFont().deriveFont(attrs));
		component.setForeground(TEXT);
	}
}
