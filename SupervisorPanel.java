package ui;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class SupervisorPanel extends JPanel {

    private JTabbedPane tabbedPane;

    // (Inventory Tab Components)
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JButton btnRefresh;
    private JButton btnDelete;
    private JButton btnAdd;

    // (Missions Tab Components)
    private JTable missionsTable;
    private DefaultTableModel missionsModel;

    // Constructor
    public SupervisorPanel() {
        this.setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();

        JPanel inventoryPanel = createInventoryPanel();
        JPanel missionPanel = createMissionsPanel();
        JPanel reportsPanel = createReportsPanel();
        tabbedPane.addTab("Inventory Management", inventoryPanel);
        tabbedPane.addTab("Missions & Lines", missionPanel);
        tabbedPane.addTab("Reports & Statistics", reportsPanel);

        this.add(tabbedPane, BorderLayout.CENTER);
    }

    // --- Inventory Methods ---

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Name", "Category", "Price", "Quantity", "Min Limit"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        inventoryTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        btnRefresh = new JButton("Refresh Data");
        btnDelete = new JButton("Delete Selected");
        btnAdd = new JButton("Add New Item");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnDelete);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadInventoryData());
        btnDelete.addActionListener(e -> deleteSelectedItem());
        btnAdd.addActionListener(e -> showAddDialog());

        loadInventoryData();

        return panel;
    }

    private void loadInventoryData() {
        tableModel.setRowCount(0);
        List<Item> items = FactoryController.getInstance().showItems();

        for (Item item : items) {
            Object[] row = {
                item.getId(),
                item.getItemName(),
                item.getCategory(),
                item.getPrice(),
                item.getQuantity(),
                item.getMinQuantity()
            };
            tableModel.addRow(row);
        }
    }

    private void deleteSelectedItem() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int itemId = (int) tableModel.getValueAt(selectedRow, 0);

        try {
            FactoryController.getInstance().removeItems(itemId);
            loadInventoryData();
            JOptionPane.showMessageDialog(this, "Item Deleted Successfully!");
        } catch (AllException.ItemNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Item", true);
        dialog.setSize(400, 350);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));

        JTextField txtName = new JTextField();
        String[] categories = {"Raw Material", "Electronics", "Wood", "Metal", "Plastic"};
        JComboBox<String> cmbCategory = new JComboBox<>(categories);
        JTextField txtPrice = new JTextField();
        JTextField txtQuantity = new JTextField();
        JTextField txtMinLimit = new JTextField();

        dialog.add(new JLabel("  Item Name:"));
        dialog.add(txtName);
        dialog.add(new JLabel("  Category:"));
        dialog.add(cmbCategory);
        dialog.add(new JLabel("  Price:"));
        dialog.add(txtPrice);
        dialog.add(new JLabel("  Quantity:"));
        dialog.add(txtQuantity);
        dialog.add(new JLabel("  Min Limit:"));
        dialog.add(txtMinLimit);

        JButton btnSave = new JButton("Save Item");
        dialog.add(new JLabel(""));
        dialog.add(btnSave);

        btnSave.addActionListener(e -> {
            try {
                String name = txtName.getText().trim();
                String category = (String) cmbCategory.getSelectedItem();

                if (name.isEmpty()) {
                    throw new Exception("Name cannot be empty!");
                }

                double price = Double.parseDouble(txtPrice.getText().trim());
                int quantity = Integer.parseInt(txtQuantity.getText().trim());
                int minLimit = Integer.parseInt(txtMinLimit.getText().trim());

                FactoryController.getInstance().addItem(name, category, price, quantity, minLimit);

                JOptionPane.showMessageDialog(dialog, "Item Added Successfully!");
                dialog.dispose();
                loadInventoryData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for Price/Quantity!", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // --- Missions Methods ---

    private JPanel createMissionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Mission ID", "Product", "Line", "Client", "Quantity", "Status", "Progress %"};

        missionsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        missionsTable = new JTable(missionsModel);
        panel.add(new JScrollPane(missionsTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton btnNewMission = new JButton("New Mission");
        JButton btnCancelMission = new JButton("Cancel Selected");
        JButton btnRefreshMissions = new JButton("Refresh Status");

        buttonPanel.add(btnNewMission);
        buttonPanel.add(btnCancelMission);
        buttonPanel.add(btnRefreshMissions);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        btnRefreshMissions.addActionListener(e -> loadMissionsData());
        btnNewMission.addActionListener(e -> showAddMissionDialog());
        btnCancelMission.addActionListener(e -> cancelSelectedMission());
        
        loadMissionsData();

        return panel;
    }

    private void loadMissionsData() {
        missionsModel.setRowCount(0);
        List<model.Mission> missions = FactoryController.getInstance().getAllMissions();

        for (model.Mission m : missions) {
            Object[] row = {
                m.getMissionId(),
                m.getAquiredProduct().getProductName(),
                m.getProductLine().getId(),
                m.getClient(),
                m.getOrderedQuantity(),
                m.getState(),
                String.format("%.1f %%", m.getAccomplishLevel())
            };
            missionsModel.addRow(row);
        }
    }

    private void showAddMissionDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Assign New Mission", true);
        dialog.setSize(400, 400);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));

        // Fields
        String[] productOptions = {"Car ", "Chair "};
        JComboBox<String> cmbProducts = new JComboBox<>(productOptions);

        JComboBox<String> cmbLines = new JComboBox<>();
        List<ProductLine> lines = FactoryController.getInstance().getProductLineList();
        for (ProductLine line : lines) {
            cmbLines.addItem("Line ID: " + line.getId());
        }

        JTextField txtQuantity = new JTextField();
        JTextField txtClient = new JTextField();
        JTextField txtStartDate = new JTextField(LocalDate.now().toString());
        JTextField txtEndDate = new JTextField();

        // Adding components
        dialog.add(new JLabel("  Select Product:"));
        dialog.add(cmbProducts);
        dialog.add(new JLabel("  Select Product Line:"));
        dialog.add(cmbLines);
        dialog.add(new JLabel("  Quantity:"));
        dialog.add(txtQuantity);
        dialog.add(new JLabel("  Client Name:"));
        dialog.add(txtClient);
        dialog.add(new JLabel("  Start Date (YYYY-MM-DD):"));
        dialog.add(txtStartDate);
        dialog.add(new JLabel("  End Date (YYYY-MM-DD):"));
        dialog.add(txtEndDate);

        JButton btnStart = new JButton("Start Mission");
        dialog.add(new JLabel(""));
        dialog.add(btnStart);

        // Action Listener
        btnStart.addActionListener(e -> {
            try {
                int quantity = Integer.parseInt(txtQuantity.getText().trim());
                String client = txtClient.getText().trim();
                LocalDate start = LocalDate.parse(txtStartDate.getText().trim());
                LocalDate end = LocalDate.parse(txtEndDate.getText().trim());

                int selectedLineIndex = cmbLines.getSelectedIndex();
                if (selectedLineIndex == -1) throw new Exception("Please select a product line!");
                ProductLine selectedLine = lines.get(selectedLineIndex);

                Product product = (Product) cmbProducts.getSelectedItem();

                FactoryController.getInstance().addMission(product, quantity, client, start, end, selectedLine);

                // Start the thread if not running
                if (selectedLine instanceof ProductLine) {
                     FactoryController.getInstance().changeLineState(selectedLine.getId(), LineState.ACTIVE);
                     Thread t = new Thread(selectedLine);
                     t.start();
                }

                JOptionPane.showMessageDialog(dialog, "Mission Started Successfully!");
                dialog.dispose();
                loadMissionsData();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // private Product createDemoProduct(String selection) throws AllException.ItemNotFoundException {
        // Map<Item, Integer> recipe = new HashMap<>();
    //     List<Item> items = FactoryController.getInstance().showItems();

    //     if (items.isEmpty()) {
    //         throw new RuntimeException("Inventory is empty! Add items first.");
    //     }

    //     if (selection.equals("Car")) {
    //         recipe.put(items.get(0), 5);
    //     } else {
    //         recipe.put(items.get(1), 2);
    //     }
    //     return new Product(selection, recipe);
    // }

    private void cancelSelectedMission() {
        int row = missionsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a mission to cancel.");
            return;
        }

        int missionId = (int) missionsModel.getValueAt(row, 0);
        int lineId = (int) missionsModel.getValueAt(row, 2);

        try {
            FactoryController.getInstance().removeMission(lineId, missionId);
            JOptionPane.showMessageDialog(this, "Mission Cancelled.");
            loadMissionsData();
        } catch (HeadlessException | AllException.MissionNotFoundException | AllException.ProductLineNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    // --- Reports Methods ---
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel controlsPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Report Configuration"));

        JRadioButton rdoPerformance = new JRadioButton("Line Performance (Accomplishment Levels)");
        JRadioButton rdoProductionHistory = new JRadioButton("Production History (All Lines)");
        JRadioButton rdoMostOrdered = new JRadioButton("Most Ordered Product (By Date)");

        ButtonGroup group = new ButtonGroup();
        group.add(rdoPerformance);
        group.add(rdoProductionHistory);
        group.add(rdoMostOrdered);
        rdoPerformance.setSelected(true); 

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.add(new JLabel("From (YYYY-MM-DD):"));
        JTextField txtStart = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
        datePanel.add(txtStart);
        datePanel.add(new JLabel("To:"));
        JTextField txtEnd = new JTextField(LocalDate.now().toString(), 10);
        datePanel.add(txtEnd);

        controlsPanel.add(rdoPerformance);
        controlsPanel.add(rdoProductionHistory);
        controlsPanel.add(rdoMostOrdered);
        controlsPanel.add(datePanel);

        JButton btnGenerate = new JButton("Generate Report");
        controlsPanel.add(btnGenerate);

        panel.add(controlsPanel, BorderLayout.NORTH);

        JTextArea txtOutput = new JTextArea();
        txtOutput.setEditable(false);
        txtOutput.setFont(new Font("Monospaced", Font.PLAIN, 14)); 
        txtOutput.setBackground(new Color(245, 245, 245)); 
        panel.add(new JScrollPane(txtOutput), BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> {
            txtOutput.setText(""); 
            StringBuilder sb = new StringBuilder();
            FactoryController controller = FactoryController.getInstance();

            try {
                if (rdoPerformance.isSelected()) {
                    sb.append("=== LINES PERFORMANCE REPORT ===\n\n");
                    Map<ProductLine, Double> levels = controller.showAllAccomplishLevels();
                    
                    if (levels.isEmpty()) sb.append("No active product lines found.\n");
                    
                    for (Map.Entry<ProductLine, Double> entry : levels.entrySet()) {
                        sb.append(String.format("Line ID: %d | Name: %s\n", entry.getKey().getId(), "Line-"+entry.getKey().getLineName()));
                        sb.append(String.format("Status: %s\n", entry.getKey().getLineState())); 
                        sb.append(String.format("Accomplishment Level: %.2f %%\n", entry.getValue()));
                        sb.append("------------------------------------------------\n");
                    }
                } 
                else if (rdoProductionHistory.isSelected()) {
                    sb.append("=== PRODUCTION HISTORY (Done Products) ===\n\n");
                    List<List<Product>> allLists = controller.allProductLinesDoneProducts();
                    
                    int lineIndex = 1;
                    boolean foundAny = false;
                    for (List<Product> prodList : allLists) {
                        if (!prodList.isEmpty()) {
                            foundAny = true;
                            sb.append(String.format(">> Product Line #%d produced:\n", lineIndex));
                            for (Product p : prodList) {
                                sb.append(String.format("   - [ID: %d] %s\n", p.getProductId(), p.getProductName()));
                            }
                            sb.append("\n");
                        }
                        lineIndex++;
                    }
                    if (!foundAny) sb.append("No products have been finished yet.\n");
                } 
                else if (rdoMostOrdered.isSelected()) {
                    LocalDate start = LocalDate.parse(txtStart.getText().trim());
                    LocalDate end = LocalDate.parse(txtEnd.getText().trim());
                    
                    sb.append(String.format("=== MOST ORDERED PRODUCT (%s to %s) ===\n\n", start, end));
                    
                    List<Product> mostOrdered = controller.mostOrderedProduct(start, end);
                    
                    if (mostOrdered.isEmpty()) {
                        sb.append("No data found for this period.\n");
                    } else {
                        sb.append("Top Product(s):\n");
                        for (Product p : mostOrdered) {
                            sb.append(String.format(" * %s (ID: %d)\n", p.getProductName(), p.getProductId()));
                        }
                    }
                }
                
                txtOutput.setText(sb.toString());

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }
}