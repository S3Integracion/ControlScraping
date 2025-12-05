package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.ListSelectionModel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;

import automatizacion.AddSitemapAction;
import automatizacion.AutomationAction;
import automatizacion.AutomationManager;
import automatizacion.DownloadCsvAction;
import automatizacion.OpenConsoleAction;
import automatizacion.RunSitemapAction;
import control.AuthService;
import control.HealthCheckService;
import control.NodeRegistry;
import entidad.NodeInfo;
import entidad.NodeStatus;
import entidad.SessionInfo;

public class Principal extends JFrame {

	private static final long serialVersionUID = 1L;

	private final SessionInfo sessionInfo;
	private final AuthService authService;
	private final NodeRegistry nodeRegistry;
	private final HealthCheckService healthCheckService;
	private final AutomationManager automationManager = new AutomationManager();

    private JTable nodeTable;
    private NodeTableModel tableModel;
    private JTextArea logArea;
    private JTextField urlField;
    private JTextField aliasField;
    private JTextField ipField;
    private JSpinner portSpinner;
    private JCheckBox addSitemap;
    private JCheckBox runSitemap;
    private JCheckBox openConsole;
    private JCheckBox downloadCsv;
    private javax.swing.Timer countdownTimer;
	private int remainingSeconds;
	private JLabel timerLabel;

	public Principal(SessionInfo sessionInfo, AuthService authService) {
		this.sessionInfo = sessionInfo;
		this.authService = authService;
		try {
			this.nodeRegistry = new NodeRegistry();
			this.healthCheckService = new HealthCheckService(nodeRegistry);
		} catch (Exception e) {
			throw new IllegalStateException("No se pudieron cargar los nodos", e);
		}
		buildUi();
		refreshNodesAsync();
	}

	private void buildUi() {
		setTitle("ControlScraping - Panel principal (" + sessionInfo.getCredential().getRole() + ")");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setPreferredSize(new Dimension(980, 660));
		JPanel contentPane = UiTheme.gradientPanel();
		contentPane.setLayout(new BorderLayout(12, 12));
		contentPane.setBorder(new EmptyBorder(12, 12, 12, 12));
		setContentPane(contentPane);

		contentPane.add(buildHeader(), BorderLayout.NORTH);
		contentPane.add(buildCenter(), BorderLayout.CENTER);
		pack();
	}

	private JPanel buildHeader() {
		JPanel header = new JPanel(new BorderLayout(12, 8));
		header.setOpaque(true);
		header.setBackground(UiTheme.CARD);
		header.setBorder(UiTheme.cardBorder());

		JPanel titles = new JPanel();
		titles.setOpaque(false);
		titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
		JLabel title = new JLabel("Panel de control");
		title.setForeground(UiTheme.TEXT);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
		titles.add(title);
		titles.add(Box.createVerticalStrut(4));
		JLabel subtitle = new JLabel("Orquesta las MINIPC y automatizaciones desde un solo lugar");
		UiTheme.setMuted(subtitle);
		titles.add(subtitle);
		header.add(titles, BorderLayout.WEST);

		JPanel urlPanel = new JPanel();
		urlPanel.setOpaque(false);
		urlPanel.setLayout(new BoxLayout(urlPanel, BoxLayout.Y_AXIS));
		JLabel urlLabel = new JLabel("URL base de Web Scraper");
		urlLabel.setForeground(UiTheme.TEXT);
		urlPanel.add(urlLabel);
		urlPanel.add(Box.createVerticalStrut(6));
		urlField = new JTextField("https://www.amazon.com/");
		UiTheme.styleField(urlField);
		urlField.setMaximumSize(new Dimension(520, 32));
		urlPanel.add(urlField);
		header.add(urlPanel, BorderLayout.CENTER);

		JPanel actions = new JPanel();
		actions.setOpaque(false);
		actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
		JLabel welcome = new JLabel(
				"Sesion: " + sessionInfo.getCredential().getUsername() + " (" + sessionInfo.getCredential().getRole() + ")");
		welcome.setOpaque(true);
		welcome.setBackground(UiTheme.ACCENT);
		welcome.setForeground(UiTheme.BACKGROUND);
		welcome.setBorder(new EmptyBorder(6, 8, 6, 8));
		welcome.setAlignmentX(Component.RIGHT_ALIGNMENT);
		JButton logoutButton = new JButton("Cerrar sesion");
		logoutButton.addActionListener(e -> logout());
		UiTheme.styleSecondaryButton(logoutButton);
		logoutButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
		actions.add(welcome);
		actions.add(Box.createVerticalStrut(8));
		actions.add(logoutButton);
		header.add(actions, BorderLayout.EAST);
		return header;
	}

	private JPanel buildCenter() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setOpaque(false);

		panel.add(buildNodesPanel(), BorderLayout.CENTER);
		panel.add(buildAutomationPanel(), BorderLayout.EAST);
		panel.add(buildFooter(), BorderLayout.SOUTH);
		return panel;
	}

    private JPanel buildNodesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UiTheme.CARD);
        panel.setBorder(UiTheme.cardBorder());

		JPanel header = new JPanel();
		header.setOpaque(false);
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		JLabel title = new JLabel("MINIPC registradas");
		title.setForeground(UiTheme.TEXT);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
		header.add(title);
		header.add(Box.createVerticalStrut(2));
		JLabel hint = new JLabel("Salud, RTT y control de nodos en vivo");
		UiTheme.setMuted(hint);
		header.add(hint);

		JPanel top = new JPanel();
		top.setOpaque(false);
		top.setLayout(new BorderLayout());
		top.add(header, BorderLayout.NORTH);
		top.add(buildNodesForm(), BorderLayout.CENTER);

        tableModel = new NodeTableModel();
		nodeTable = new JTable(tableModel);
		nodeTable.setRowHeight(24);
		nodeTable.setIntercellSpacing(new Dimension(0, 4));
		nodeTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		UiTheme.styleTable(nodeTable);
		DefaultTableCellRenderer stripeRenderer = new AlternatingRowRenderer();
		nodeTable.setDefaultRenderer(String.class, stripeRenderer);
		nodeTable.setDefaultRenderer(Long.class, stripeRenderer);
		nodeTable.setDefaultRenderer(Boolean.class, new AlternatingBooleanRenderer());
		TableColumn selectColumn = nodeTable.getColumnModel().getColumn(0);
		selectColumn.setPreferredWidth(60);
		selectColumn.setMaxWidth(80);

		JScrollPane scrollPane = new JScrollPane(nodeTable);
		UiTheme.styleScrollPane(scrollPane);
		panel.add(scrollPane, BorderLayout.CENTER);

        panel.add(buildNodesFooter(), BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildNodesForm() {
        JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 0, 4, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel aliasLabel = new JLabel("Alias");
		aliasLabel.setForeground(UiTheme.TEXT);
        form.add(aliasLabel, gbc);
        aliasField = new JTextField(10);
		UiTheme.styleField(aliasField);
        gbc.gridx = 1;
        form.add(aliasField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel ipLabel = new JLabel("IP");
		ipLabel.setForeground(UiTheme.TEXT);
        form.add(ipLabel, gbc);
        ipField = new JTextField(12);
		UiTheme.styleField(ipField);
        gbc.gridx = 1;
        form.add(ipField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel portLabel = new JLabel("Puerto");
		portLabel.setForeground(UiTheme.TEXT);
        form.add(portLabel, gbc);
        portSpinner = new JSpinner(new SpinnerNumberModel(9222, 1, 65535, 1));
		UiTheme.styleSpinner(portSpinner);
        gbc.gridx = 1;
        form.add(portSpinner, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridheight = 3;
        gbc.fill = GridBagConstraints.VERTICAL;
        JPanel buttons = new JPanel(new GridBagLayout());
		buttons.setOpaque(false);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.gridx = 0;
        gbc2.gridy = 0;
        gbc2.insets = new Insets(2, 2, 2, 2);
        JButton addButton = new JButton("Agregar");
        addButton.addActionListener(e -> addNode());
		UiTheme.styleButton(addButton);
        buttons.add(addButton, gbc2);

        gbc2.gridy++;
        JButton removeButton = new JButton("Eliminar seleccionados");
        removeButton.addActionListener(e -> removeSelectedNodes());
		UiTheme.styleSecondaryButton(removeButton);
        buttons.add(removeButton, gbc2);
        form.add(buttons, gbc);
        return form;
    }

    private JPanel buildNodesFooter() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		buttons.setOpaque(false);
        JButton refresh = new JButton("Refrescar estado");
        refresh.addActionListener(e -> refreshNodesAsync());
		UiTheme.styleButton(refresh);
        buttons.add(refresh);

        JButton selectAll = new JButton("Seleccionar todo");
        selectAll.addActionListener(e -> tableModel.setAllSelected(true));
		UiTheme.styleSecondaryButton(selectAll);
        buttons.add(selectAll);

        JButton clear = new JButton("Limpiar seleccion");
        clear.addActionListener(e -> tableModel.setAllSelected(false));
		UiTheme.styleSecondaryButton(clear);
        buttons.add(clear);
        return buttons;
    }

	private JPanel buildAutomationPanel() {
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.setBackground(UiTheme.CARD);
		panel.setBorder(UiTheme.cardBorder());
		panel.setPreferredSize(new Dimension(340, 10));

		JPanel content = new JPanel();
		content.setOpaque(false);
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		JLabel title = new JLabel("Acciones y programacion");
		title.setForeground(UiTheme.TEXT);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
		content.add(title);
		content.add(Box.createVerticalStrut(4));
		JLabel hint = new JLabel("Elige los pasos para los nodos seleccionados");
		UiTheme.setMuted(hint);
		content.add(hint);
		content.add(Box.createVerticalStrut(8));

		JPanel actions = new JPanel(new GridBagLayout());
		actions.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.anchor = GridBagConstraints.WEST;
		gbc.insets = new Insets(4, 4, 4, 4);

		addSitemap = new JCheckBox("Agregar sitemap a Web Scraper");
		UiTheme.styleCheckBox(addSitemap);
		runSitemap = new JCheckBox("Ejecutar sitemap seleccionado");
		UiTheme.styleCheckBox(runSitemap);
		openConsole = new JCheckBox("Abrir consola Web Scraper");
		UiTheme.styleCheckBox(openConsole);
		downloadCsv = new JCheckBox("Descargar CSV generado");
		UiTheme.styleCheckBox(downloadCsv);

		actions.add(addSitemap, gbc);
		gbc.gridy++;
		actions.add(runSitemap, gbc);
		gbc.gridy++;
		actions.add(openConsole, gbc);
		gbc.gridy++;
		actions.add(downloadCsv, gbc);
		gbc.gridy++;

		JPanel timerPanel = new JPanel(new GridBagLayout());
		timerPanel.setOpaque(false);
		GridBagConstraints tgbc = new GridBagConstraints();
		tgbc.gridx = 0;
		tgbc.gridy = 0;
		tgbc.insets = new Insets(4, 4, 4, 4);
		tgbc.anchor = GridBagConstraints.WEST;
		JLabel timerText = new JLabel("Temporizador (segundos):");
		timerText.setForeground(UiTheme.TEXT);
		timerPanel.add(timerText, tgbc);

		JSpinner secondsSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 3600, 1));
		UiTheme.styleSpinner(secondsSpinner);
		tgbc.gridx = 1;
		timerPanel.add(secondsSpinner, tgbc);

		JButton scheduleButton = new JButton("Programar ejecucion");
		tgbc.gridx = 0;
		tgbc.gridy = 1;
		timerPanel.add(scheduleButton, tgbc);
		timerLabel = new JLabel(" ");
		timerLabel.setForeground(UiTheme.ACCENT);
		tgbc.gridx = 1;
		timerPanel.add(timerLabel, tgbc);

		UiTheme.styleSecondaryButton(scheduleButton);
		scheduleButton.addActionListener(e -> scheduleRun((Integer) secondsSpinner.getValue()));

		JButton runNow = new JButton("Ejecutar ahora");
		runNow.addActionListener(e -> runActions(false));
		UiTheme.styleButton(runNow);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		buttons.setOpaque(false);
		buttons.add(runNow);

		content.add(actions);
		content.add(Box.createVerticalStrut(10));
		content.add(timerPanel);
		content.add(Box.createVerticalStrut(10));
		content.add(buttons);

		panel.add(content, BorderLayout.CENTER);
		return panel;
	}

	private JPanel buildFooter() {
		JPanel footer = new JPanel(new BorderLayout(8, 8));
		footer.setBackground(UiTheme.CARD);
		footer.setBorder(UiTheme.cardBorder());

		JPanel header = new JPanel();
		header.setOpaque(false);
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		JLabel title = new JLabel("Bitacora");
		title.setForeground(UiTheme.TEXT);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
		header.add(title);
		JLabel subtitle = new JLabel("Monitorea el avance de las acciones y errores");
		UiTheme.setMuted(subtitle);
		header.add(subtitle);
		footer.add(header, BorderLayout.NORTH);

		logArea = new JTextArea(8, 30);
		logArea.setEditable(false);
		logArea.setBackground(UiTheme.BACKGROUND);
		logArea.setForeground(UiTheme.TEXT);
		logArea.setCaretColor(UiTheme.ACCENT);
		logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		logArea.setBorder(new EmptyBorder(8, 8, 8, 8));
		JScrollPane scrollPane = new JScrollPane(logArea);
		UiTheme.styleScrollPane(scrollPane);
		footer.add(scrollPane, BorderLayout.CENTER);
		return footer;
	}

    private void refreshNodesAsync() {
        SwingWorker<List<NodeInfo>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<NodeInfo> doInBackground() throws Exception {
                return healthCheckService.refreshStatus();
			}

			@Override
			protected void done() {
				try {
					List<NodeInfo> nodes = get();
					tableModel.setNodes(nodes);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				} catch (ExecutionException ex) {
					appendLog("Error al refrescar nodos: " + ex.getCause().getMessage());
				}
			}
        };
        worker.execute();
    }

    private void addNode() {
        String alias = aliasField.getText().trim();
        String ip = ipField.getText().trim();
        int port = (Integer) portSpinner.getValue();
        if (alias.isEmpty() || ip.isEmpty()) {
            appendLog("Alias e IP son obligatorios.\n");
            return;
        }
        try {
            nodeRegistry.addNode(new entidad.NodeEndpoint(alias, ip, port));
            appendLog("Nodo agregado: " + alias + " (" + ip + ":" + port + ")\n");
            aliasField.setText("");
            ipField.setText("");
            refreshNodesAsync();
        } catch (Exception ex) {
            appendLog("No se pudo agregar nodo: " + ex.getMessage() + "\n");
        }
    }

    private void removeSelectedNodes() {
        List<NodeInfo> selected = tableModel.getSelectedNodes();
        if (selected.isEmpty()) {
            appendLog("Seleccione al menos un nodo para eliminar.\n");
            return;
        }
        List<String> aliases = new ArrayList<>();
        for (NodeInfo info : selected) {
            aliases.add(info.getEndpoint().getAlias());
        }
        try {
            nodeRegistry.removeByAliases(aliases);
            appendLog("Nodos eliminados: " + String.join(", ", aliases) + "\n");
            refreshNodesAsync();
        } catch (Exception ex) {
            appendLog("No se pudo eliminar nodos: " + ex.getMessage() + "\n");
        }
    }

	private void logout() {
		if (countdownTimer != null) {
			countdownTimer.stop();
		}
		automationManager.shutdown();
		authService.logout();
		dispose();
		Login login = new Login(authService);
		login.setLocationRelativeTo(null);
		login.setVisible(true);
	}

    private void runActions(boolean scheduled) {
        List<NodeInfo> targets = tableModel.getSelectedNodes();
        if (targets.isEmpty()) {
            appendLog("Seleccione al menos un MINIPC.\n");
            return;
        }
        List<AutomationAction> actions = selectedActions();
        if (actions.isEmpty()) {
            appendLog("Seleccione al menos una accion a ejecutar.\n");
            return;
        }

        String prefix = scheduled ? "[Programado] " : "";
        appendLog(prefix + "Ejecutando acciones en " + targets.size() + " MINIPC.\n");
        String url = urlField.getText().trim();
        automationManager.runActions(targets, url, actions, this::appendLog);
    }

    private List<AutomationAction> selectedActions() {
        List<AutomationAction> actions = new ArrayList<>();
        if (addSitemap.isSelected()) {
            actions.add(new AddSitemapAction());
        }
        if (runSitemap.isSelected()) {
            actions.add(new RunSitemapAction());
        }
        if (openConsole.isSelected()) {
            actions.add(new OpenConsoleAction());
        }
        if (downloadCsv.isSelected()) {
            actions.add(new DownloadCsvAction());
        }
        return actions;
    }

	private void scheduleRun(int seconds) {
		if (countdownTimer != null && countdownTimer.isRunning()) {
			countdownTimer.stop();
		}
		remainingSeconds = seconds;
		timerLabel.setText(remainingSeconds + " s");
		countdownTimer = new javax.swing.Timer(1000, e -> {
			remainingSeconds--;
			if (remainingSeconds <= 0) {
				timerLabel.setText("Ejecutando...");
				countdownTimer.stop();
				runActions(true);
				timerLabel.setText("Listo");
			} else {
				timerLabel.setText(remainingSeconds + " s");
			}
		});
		countdownTimer.start();
		appendLog("Tareas programadas en " + seconds + " segundos.\n");
	}

	private void appendLog(String message) {
		SwingUtilities.invokeLater(() -> {
			logArea.append(message);
			logArea.setCaretPosition(logArea.getDocument().getLength());
		});
	}

	@Override
	public void dispose() {
		automationManager.shutdown();
		super.dispose();
	}

	private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			if (isSelected) {
				setBackground(UiTheme.ACCENT_DARK);
				setForeground(UiTheme.BACKGROUND);
			} else {
				setBackground(row % 2 == 0 ? UiTheme.CARD : UiTheme.PANEL);
				setForeground(UiTheme.TEXT);
			}
			setBorder(new EmptyBorder(4, 6, 4, 6));
			return this;
		}
	}

	private static class AlternatingBooleanRenderer extends JCheckBox implements javax.swing.table.TableCellRenderer {
		private static final long serialVersionUID = 1L;

		public AlternatingBooleanRenderer() {
			setHorizontalAlignment(CENTER);
			setOpaque(true);
		}

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
				int row, int column) {
			setSelected(Boolean.TRUE.equals(value));
			if (isSelected) {
				setBackground(UiTheme.ACCENT_DARK);
				setForeground(UiTheme.BACKGROUND);
			} else {
				setBackground(row % 2 == 0 ? UiTheme.CARD : UiTheme.PANEL);
				setForeground(UiTheme.TEXT);
			}
			return this;
		}
	}

	private static class NodeTableModel extends AbstractTableModel {
		private static final long serialVersionUID = 1L;
        private final List<NodeInfo> nodes = new ArrayList<>();
        private final List<Boolean> selection = new ArrayList<>();
        private final String[] headers = {"Usar", "Alias", "IP:Puerto", "Estado", "RTT ms"};

        public void setNodes(List<NodeInfo> newNodes) {
            nodes.clear();
            selection.clear();
            nodes.addAll(newNodes);
            for (int i = 0; i < newNodes.size(); i++) {
                selection.add(Boolean.FALSE);
            }
            fireTableDataChanged();
        }

		public List<NodeInfo> getSelectedNodes() {
			List<NodeInfo> selected = new ArrayList<>();
			for (int i = 0; i < nodes.size(); i++) {
				if (Boolean.TRUE.equals(selection.get(i))) {
					selected.add(nodes.get(i));
				}
			}
			return selected;
		}

		public void setAllSelected(boolean value) {
			for (int i = 0; i < selection.size(); i++) {
				selection.set(i, value);
			}
			fireTableRowsUpdated(0, Math.max(0, selection.size() - 1));
		}

		@Override
		public int getRowCount() {
			return nodes.size();
		}

		@Override
		public int getColumnCount() {
			return headers.length;
		}

		@Override
		public String getColumnName(int column) {
			return headers[column];
		}

		@Override
		public Class<?> getColumnClass(int columnIndex) {
			return switch (columnIndex) {
				case 0 -> Boolean.class;
				case 4 -> Long.class;
				default -> String.class;
			};
		}

		@Override
		public boolean isCellEditable(int rowIndex, int columnIndex) {
			return columnIndex == 0;
		}

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			NodeInfo info = nodes.get(rowIndex);
			return switch (columnIndex) {
				case 0 -> selection.get(rowIndex);
				case 1 -> info.getEndpoint().getAlias();
				case 2 -> info.getEndpoint().getIp() + ":" + info.getEndpoint().getPort();
				case 3 -> formatStatus(info.getStatus());
				case 4 -> info.getResponseTimeMillis() >= 0 ? info.getResponseTimeMillis() : null;
				default -> "";
			};
		}

		@Override
		public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
			if (columnIndex == 0 && rowIndex < selection.size()) {
				selection.set(rowIndex, (Boolean) aValue);
			}
		}

		private String formatStatus(NodeStatus status) {
			return status == null ? "DESCONOCIDO" : status.name();
		}
	}
}
