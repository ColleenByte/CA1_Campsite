package org.example;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;

import java.io.File;

/** Controller for main.fxml. Reads input, calls CampsiteManager, shows results. */
public class MainController {

    private static final String SAVE_FILE = "campsiteData.xml";

    private CampsiteManager manager = new CampsiteManager();
    private SmartFindResult lastSmartFind; // used by "Book It"

    // ---------- Campsites tab ----------
    @FXML private TextField csNameField, csAddressField, csContactField;
    @FXML private FlowPane csFacilitiesPane, plotFacilitiesPane, sfFacilitiesPane; // facility tick boxes
    @FXML private ComboBox<String> csStarsCombo;
    @FXML private ComboBox<String> areaCampsiteCombo;
    @FXML private TextField areaIdField, areaDescField;
    @FXML private ComboBox<String> plotCampsiteCombo, plotAreaCombo, plotTypeCombo;
    @FXML private CheckBox plotPoweredCheck;
    @FXML private TextField plotIdField, plotBedroomsField, plotBedsField, plotSizeField,
            plotCostField, plotPhotoField;

    // ---------- Guests tab ----------
    @FXML private TextField guestNameField, guestAddressField, guestPhoneField, guestEmailField, guestNotesField;
    @FXML private DatePicker guestDobPicker;
    @FXML private ListView<String> guestListView;
    @FXML private TextField recordGuestIdField;
    @FXML private TextArea guestRecordArea;

    // ---------- Bookings tab ----------
    @FXML private TextField bookGuestIdField, bookNumGuestsField, bookMinSizeField, bookMinBedroomsField, bookBudgetField;
    @FXML private ComboBox<String> bookCampsiteCombo, bookAreaCombo, bookTypeCombo;
    @FXML private DatePicker bookStartPicker, bookEndPicker;
    @FXML private CheckBox bookPowerCheck;
    @FXML private TextField cancelBookingIdField;
    @FXML private TextArea bookingResultArea;

    // ---------- Pending bookings tab ----------
    @FXML private ComboBox<String> reportCampsiteCombo;
    @FXML private TextArea reportArea;

    // ---------- Drill down tab ----------
    @FXML private TreeView<Object> drillTree;
    @FXML private TextArea detailsArea;
    @FXML private ImageView plotImageView;

    // ---------- Smart find tab ----------
    @FXML private TextField sfGuestsField, sfBudgetField, sfNightsField, sfFlexField, sfGuestIdField;
    @FXML private ComboBox<String> sfStarsCombo, sfTypeCombo;
    @FXML private DatePicker sfStartPicker;
    @FXML private CheckBox sfPowerCheck;
    @FXML private TextArea sfResultArea;

    // ---------- Status bar ----------
    @FXML private Label statusLabel;

    /** Runs after FXML loads. Fills the drop downs. */
    @FXML
    public void initialize() {
        for (int i = 1; i <= 5; i++) {
            csStarsCombo.getItems().add(String.valueOf(i));
            sfStarsCombo.getItems().add(String.valueOf(i));
        }
        csStarsCombo.setValue("3");
        sfStarsCombo.setValue("1");

        plotTypeCombo.getItems().addAll(Plot.MOBILE_HOME, Plot.BUNGALOW, Plot.APARTMENT, Plot.EMPTY_PITCH);
        plotTypeCombo.setValue(Plot.EMPTY_PITCH);

        // booking and smart find also allow "Any"
        bookTypeCombo.getItems().addAll(CampsiteManager.ANY_TYPE,
                Plot.MOBILE_HOME, Plot.BUNGALOW, Plot.APARTMENT, Plot.EMPTY_PITCH);
        bookTypeCombo.setValue(CampsiteManager.ANY_TYPE);
        sfTypeCombo.getItems().addAll(CampsiteManager.ANY_TYPE,
                Plot.MOBILE_HOME, Plot.BUNGALOW, Plot.APARTMENT, Plot.EMPTY_PITCH);
        sfTypeCombo.setValue(CampsiteManager.ANY_TYPE);

        // show details of the clicked tree item
        drillTree.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldItem, newItem) -> showDetails(newItem));

        refreshAll();
    }

    // =====================================================================
    //  Campsites tab
    // =====================================================================

    @FXML
    private void handleAddCampsite(ActionEvent event) {
        String name = csNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter a campsite name.");
            return;
        }
        int stars = Integer.parseInt(csStarsCombo.getValue());
        Campsite campsite = new Campsite(name, csAddressField.getText().trim(), stars,
                csContactField.getText().trim(), getTickedFacilities(csFacilitiesPane));

        if (manager.addCampsite(campsite)) {
            setStatus("Added campsite " + name);
            csNameField.clear();
            csAddressField.clear();
            csContactField.clear();
            clearFacilityTicks(csFacilitiesPane);
            refreshAll();
        } else {
            showError("A campsite called " + name + " already exists.");
        }
    }

    /** Joins the ticked boxes in a pane into text, e.g. "Pool, Gym". */
    private String getTickedFacilities(FlowPane pane) {
        String result = "";
        for (Node node : pane.getChildren()) {
            CheckBox box = (CheckBox) node;
            if (box.isSelected()) {
                if (!result.isEmpty()) {
                    result += ", ";
                }
                result += box.getText();
            }
        }
        return result;
    }

    /** Unticks every box in a pane. */
    private void clearFacilityTicks(FlowPane pane) {
        for (Node node : pane.getChildren()) {
            ((CheckBox) node).setSelected(false);
        }
    }

    @FXML
    private void handleAddArea(ActionEvent event) {
        String campsiteName = areaCampsiteCombo.getValue();
        String areaId = areaIdField.getText().trim();
        if (campsiteName == null || areaId.isEmpty()) {
            showError("Please pick a campsite and enter an area ID.");
            return;
        }

        if (manager.addArea(campsiteName, new CampingArea(areaId, areaDescField.getText().trim()))) {
            setStatus("Added camping area " + areaId + " to " + campsiteName);
            areaIdField.clear();
            areaDescField.clear();
            refreshAll();
        } else {
            showError("The area ID " + areaId + " is already used in " + campsiteName + ".");
        }
    }

    /** Shows the chosen campsite's areas on the plot form. */
    @FXML
    private void handlePlotCampsiteChanged(ActionEvent event) {
        fillAreaCombo(plotAreaCombo, plotCampsiteCombo.getValue());
    }

    @FXML
    private void handleAddPlot(ActionEvent event) {
        try {
            String campsiteName = plotCampsiteCombo.getValue();
            String areaId = plotAreaCombo.getValue();
            String plotId = plotIdField.getText().trim();
            if (campsiteName == null || areaId == null || plotId.isEmpty()) {
                showError("Please pick a campsite and area, and enter a plot ID.");
                return;
            }

            Plot plot = new Plot(plotId, plotTypeCombo.getValue(), plotPoweredCheck.isSelected(),
                    readInt(plotBedroomsField, "Bedrooms", 0),
                    readInt(plotBedsField, "Beds", 0),
                    readDouble(plotSizeField, "Size", -1),
                    getTickedFacilities(plotFacilitiesPane),
                    readDouble(plotCostField, "Cost per night", -1),
                    plotPhotoField.getText().trim());

            if (manager.addPlot(campsiteName, areaId, plot)) {
                setStatus("Added plot " + plotId + " to " + areaId);
                plotIdField.clear();
                plotBedroomsField.clear();
                plotBedsField.clear();
                plotSizeField.clear();
                clearFacilityTicks(plotFacilitiesPane);
                plotCostField.clear();
                plotPhotoField.clear();
                refreshAll();
            } else {
                showError("The plot ID " + plotId + " is already used in that area.");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    // =====================================================================
    //  Guests tab
    // =====================================================================

    @FXML
    private void handleAddGuest(ActionEvent event) {
        String name = guestNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter the guest's name.");
            return;
        }
        Guest guest = manager.addGuest(name, guestDobPicker.getValue(), guestAddressField.getText().trim(),
                guestPhoneField.getText().trim(), guestEmailField.getText().trim(),
                guestNotesField.getText().trim());

        setStatus("Added guest " + name + " with ID " + guest.getGuestId());
        guestNameField.clear();
        guestDobPicker.setValue(null);
        guestAddressField.clear();
        guestPhoneField.clear();
        guestEmailField.clear();
        guestNotesField.clear();
        refreshAll();
    }

    @FXML
    private void handleViewGuestRecord(ActionEvent event) {
        try {
            int id = readInt(recordGuestIdField, "Guest ID", -1);
            guestRecordArea.setText(manager.getGuestRecord(id));
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    /** Shows the clicked guest's record. */
    @FXML
    private void handleGuestListClicked(MouseEvent event) {
        int index = guestListView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            Guest guest = manager.getGuests().get(index); // same order as the linked list
            recordGuestIdField.setText(String.valueOf(guest.getGuestId()));
            guestRecordArea.setText(manager.getGuestRecord(guest.getGuestId()));
        }
    }

    // =====================================================================
    //  Bookings tab
    // =====================================================================

    @FXML
    private void handleBookCampsiteChanged(ActionEvent event) {
        fillAreaCombo(bookAreaCombo, bookCampsiteCombo.getValue());
    }

    @FXML
    private void handleMakeBooking(ActionEvent event) {
        try {
            int guestId = readInt(bookGuestIdField, "Guest ID", -1);
            if (bookCampsiteCombo.getValue() == null || bookAreaCombo.getValue() == null) {
                showError("Please pick a campsite and camping area.");
                return;
            }

            Booking booking = manager.makeBooking(guestId,
                    bookCampsiteCombo.getValue(), bookAreaCombo.getValue(),
                    bookStartPicker.getValue(), bookEndPicker.getValue(),
                    readInt(bookNumGuestsField, "Number of guests", -1),
                    bookTypeCombo.getValue(), bookPowerCheck.isSelected(),
                    readDouble(bookMinSizeField, "Min size", 0),
                    readInt(bookMinBedroomsField, "Min bedrooms", 0),
                    readDouble(bookBudgetField, "Budget", -1));

            if (booking == null) {
                bookingResultArea.setText("Sorry, no suitable plot/pitch is available in that camping area "
                        + "for those dates and preferences.");
            } else {
                bookingResultArea.setText("Booking made!\n\n" + booking.getDetails());
                setStatus("Made booking #" + booking.getBookingId());
                refreshAll();
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleCancelBooking(ActionEvent event) {
        try {
            int bookingId = readInt(cancelBookingIdField, "Booking ID", -1);
            cancelBooking(bookingId);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    /** Used by the Bookings and Drill Down tabs. */
    private void cancelBooking(int bookingId) {
        if (manager.cancelBooking(bookingId)) {
            bookingResultArea.setText("Booking #" + bookingId + " has been cancelled.");
            setStatus("Cancelled booking #" + bookingId);
            refreshAll();
        } else {
            showError("Booking #" + bookingId + " was not found or is already complete.");
        }
    }

    // =====================================================================
    //  Pending bookings tab
    // =====================================================================

    @FXML
    private void handleViewCampsiteBookings(ActionEvent event) {
        if (reportCampsiteCombo.getValue() == null) {
            showError("Please pick a campsite.");
            return;
        }
        reportArea.setText(manager.getPendingBookingsReport(reportCampsiteCombo.getValue()));
    }

    @FXML
    private void handleViewAllBookings(ActionEvent event) {
        reportArea.setText(manager.getAllPendingBookingsReport());
    }

    // =====================================================================
    //  Drill down tab
    // =====================================================================

    @FXML
    private void handleDrillTabSelected(Event event) {
        buildTree();
    }

    @FXML
    private void handleRefreshTree(ActionEvent event) {
        buildTree();
    }

    /** Builds the tree: campsites > areas > plots > bookings. */
    private void buildTree() {
        TreeItem<Object> root = new TreeItem<>("All Campsites");
        root.setExpanded(true);

        for (Campsite c : manager.getCampsites()) {
            TreeItem<Object> campsiteItem = new TreeItem<>(c);
            for (CampingArea a : c.getCampingAreas()) {
                TreeItem<Object> areaItem = new TreeItem<>(a);
                for (Plot p : a.getPlots()) {
                    TreeItem<Object> plotItem = new TreeItem<>(p);
                    for (Booking b : p.getBookings()) {
                        plotItem.getChildren().add(new TreeItem<>(b));
                    }
                    areaItem.getChildren().add(plotItem);
                }
                campsiteItem.getChildren().add(areaItem);
            }
            root.getChildren().add(campsiteItem);
        }
        drillTree.setRoot(root);
    }

    /** Shows details of the clicked tree item. */
    private void showDetails(TreeItem<Object> item) {
        plotImageView.setImage(null);
        if (item == null) {
            detailsArea.clear();
            return;
        }

        Object value = item.getValue();
        if (value instanceof Campsite) {
            detailsArea.setText(((Campsite) value).getDetails());
        } else if (value instanceof CampingArea) {
            detailsArea.setText(((CampingArea) value).getDetails());
        } else if (value instanceof Plot) {
            Plot plot = (Plot) value;
            detailsArea.setText(plot.getDetails());
            showPhoto(plot.getPhotoUrl());
        } else if (value instanceof Booking) {
            Booking booking = (Booking) value;
            Guest guest = manager.findGuest(booking.getGuestId());
            String guestName = (guest == null) ? "unknown" : guest.getName();
            detailsArea.setText(booking.getDetails() + "\nGuest name: " + guestName);
        } else {
            detailsArea.setText("Campsites in system: " + manager.getCampsites().size());
        }
    }

    /** Loads the plot's photo, if it has one. */
    private void showPhoto(String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        try {
            plotImageView.setImage(new Image(url, true)); // load in background
        } catch (IllegalArgumentException e) {
            setStatus("Could not load photo: " + url);
        }
    }

    @FXML
    private void handleCancelSelectedBooking(ActionEvent event) {
        TreeItem<Object> item = drillTree.getSelectionModel().getSelectedItem();
        if (item == null || !(item.getValue() instanceof Booking)) {
            showError("Please select a booking in the tree first.");
            return;
        }
        Booking booking = (Booking) item.getValue();
        cancelBooking(booking.getBookingId());
    }

    @FXML
    private void handleRemoveSelectedPlot(ActionEvent event) {
        TreeItem<Object> item = drillTree.getSelectionModel().getSelectedItem();
        if (item == null || !(item.getValue() instanceof Plot)) {
            showError("Please select a plot/pitch in the tree first.");
            return;
        }
        // plot's parent is its area; area's parent is the campsite
        Plot plot = (Plot) item.getValue();
        CampingArea area = (CampingArea) item.getParent().getValue();
        Campsite campsite = (Campsite) item.getParent().getParent().getValue();

        if (!confirm("Remove plot " + plot.getPlotId() + "? Its pending bookings will be moved if possible.")) {
            return;
        }
        String report = manager.removePlot(campsite.getName(), area.getAreaId(), plot.getPlotId());
        showInfo(report);
        refreshAll();
    }

    // =====================================================================
    //  Smart find tab
    // =====================================================================

    @FXML
    private void handleSmartFind(ActionEvent event) {
        try {
            lastSmartFind = manager.smartFind(
                    readInt(sfGuestsField, "Number of guests", -1),
                    readDouble(sfBudgetField, "Budget", -1),
                    Integer.parseInt(sfStarsCombo.getValue()),
                    sfStartPicker.getValue(),
                    readInt(sfNightsField, "Nights", -1),
                    getTickedFacilities(sfFacilitiesPane),
                    sfTypeCombo.getValue(),
                    sfPowerCheck.isSelected(),
                    readInt(sfFlexField, "Flexible days", 7));

            if (lastSmartFind == null) {
                sfResultArea.setText("Sorry, nothing matches those requirements.");
            } else {
                String text = lastSmartFind.toString();
                if (!lastSmartFind.getStartDate().equals(sfStartPicker.getValue())) {
                    text += "\n\n(Nothing was free on your chosen date, so the dates were moved.)";
                }
                sfResultArea.setText(text + "\n\nEnter a guest ID and press Book It to book this.");
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBookSmartFind(ActionEvent event) {
        if (lastSmartFind == null) {
            showError("Please do a search first.");
            return;
        }
        try {
            int guestId = readInt(sfGuestIdField, "Guest ID", -1);
            Booking booking = manager.bookSmartFindResult(guestId, lastSmartFind,
                    readInt(sfGuestsField, "Number of guests", -1),
                    sfTypeCombo.getValue(), sfPowerCheck.isSelected(),
                    readDouble(sfBudgetField, "Budget", -1));

            if (booking == null) {
                showError("That plot is no longer free. Please search again.");
            } else {
                sfResultArea.setText("Booking made!\n\n" + booking.getDetails());
                setStatus("Made booking #" + booking.getBookingId());
                lastSmartFind = null;
                refreshAll();
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    // =====================================================================
    //  File menu
    // =====================================================================

    @FXML
    private void handleSave(ActionEvent event) {
        try {
            manager.save(new File(SAVE_FILE));
            setStatus("Saved to " + SAVE_FILE);
        } catch (Exception e) {
            showError("Could not save: " + e.getMessage());
        }
    }

    @FXML
    private void handleLoad(ActionEvent event) {
        try {
            manager.load(new File(SAVE_FILE));
            setStatus("Loaded from " + SAVE_FILE);
            refreshAll();
        } catch (Exception e) {
            showError("Could not load " + SAVE_FILE + ": " + e.getMessage());
        }
    }

    @FXML
    private void handleSampleData(ActionEvent event) {
        manager.addSampleData();
        setStatus("Sample data added");
        refreshAll();
    }

    @FXML
    private void handleReset(ActionEvent event) {
        if (confirm("This will delete ALL data in the system. Are you sure?")) {
            manager.reset();
            setStatus("System reset");
            refreshAll();
        }
    }

    @FXML
    private void handleExit(ActionEvent event) {
        Platform.exit();
    }

    // =====================================================================
    //  Helper methods
    // =====================================================================

    /** Refreshes drop downs, guest list and tree after a change. */
    private void refreshAll() {
        fillCampsiteCombo(areaCampsiteCombo);
        fillCampsiteCombo(plotCampsiteCombo);
        fillCampsiteCombo(bookCampsiteCombo);
        fillCampsiteCombo(reportCampsiteCombo);
        fillAreaCombo(plotAreaCombo, plotCampsiteCombo.getValue());
        fillAreaCombo(bookAreaCombo, bookCampsiteCombo.getValue());

        guestListView.getItems().clear();
        for (Guest g : manager.getGuests()) {
            guestListView.getItems().add(g.toString());
        }

        buildTree();
        detailsArea.clear();
    }

    /** Fills a drop down with campsite names, keeping the current choice. */
    private void fillCampsiteCombo(ComboBox<String> combo) {
        String current = combo.getValue();
        combo.getItems().clear();
        for (Campsite c : manager.getCampsites()) {
            combo.getItems().add(c.getName());
        }
        if (current != null && manager.findCampsite(current) != null) {
            combo.setValue(current);
        } else {
            combo.setValue(null);
        }
    }

    /** Fills a drop down with a campsite's area IDs. */
    private void fillAreaCombo(ComboBox<String> combo, String campsiteName) {
        String current = combo.getValue();
        combo.getItems().clear();
        Campsite campsite = (campsiteName == null) ? null : manager.findCampsite(campsiteName);
        if (campsite != null) {
            for (CampingArea a : campsite.getCampingAreas()) {
                combo.getItems().add(a.getAreaId());
            }
        }
        if (current != null && combo.getItems().contains(current)) {
            combo.setValue(current);
        } else {
            combo.setValue(null);
        }
    }

    /** Reads an int from a field. Empty uses the default (-1 = required). */
    private int readInt(TextField field, String name, int defaultValue) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            if (defaultValue == -1) {
                throw new IllegalArgumentException(name + " is required.");
            }
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(text);
            if (value < 0) {
                throw new IllegalArgumentException(name + " can't be negative.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number.");
        }
    }

    /** Like readInt, for decimals. */
    private double readDouble(TextField field, String name, double defaultValue) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            if (defaultValue == -1) {
                throw new IllegalArgumentException(name + " is required.");
            }
            return defaultValue;
        }
        try {
            double value = Double.parseDouble(text);
            if (value < 0) {
                throw new IllegalArgumentException(name + " can't be negative.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a number.");
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** Yes/no dialog. True if OK pressed. */
    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
