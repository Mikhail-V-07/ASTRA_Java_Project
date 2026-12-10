
package astra.ui.view;

import astra.model.CrewMember;
import astra.repository.CrewMemberRepository;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;

public class CrewMembersView extends VBox {

    private final CrewMemberRepository repository =
            new CrewMemberRepository();

    private final TableView<CrewMember> table =
            new TableView<>();

    private final Label countLabel =
            new Label("0 crew members");

    private final TextField nameField = new TextField();
    private final TextField ageField = new TextField();
    private final ComboBox<String> genderBox = new ComboBox<>();
    private final TextField heightField = new TextField();
    private final TextField weightField = new TextField();
    private final TextField positionField = new TextField();

    public CrewMembersView() {

        setSpacing(22);
        setPadding(new Insets(25, 30, 25, 30));
        getStyleClass().add("dashboard");

        // Heading
        Label title = new Label("Crew Members");
        title.getStyleClass().add("dashboard-title");

        Label subtitle = new Label(
                "Manage astronaut profiles and crew information"
        );
        subtitle.getStyleClass().add("dashboard-subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Registration form
        Label formTitle = new Label("Register New Crew Member");
        formTitle.getStyleClass().add("section-title");

        nameField.setPromptText("Full name");
        ageField.setPromptText("Age");
        genderBox.getItems().addAll("M", "F");
        genderBox.setPromptText("Gender");
        heightField.setPromptText("Height (cm)");
        weightField.setPromptText("Weight (kg)");
        positionField.setPromptText("Position");

        Button addButton = new Button("Add Crew Member");
        addButton.getStyleClass().add("primary-button");
        addButton.setOnAction(event -> addCrewMember());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        form.add(nameField, 0, 0);
        form.add(ageField, 1, 0);
        form.add(genderBox, 2, 0);

        form.add(heightField, 0, 1);
        form.add(weightField, 1, 1);
        form.add(positionField, 2, 1);

        form.add(addButton, 3, 1);

        ColumnConstraints column = new ColumnConstraints();
        column.setHgrow(Priority.ALWAYS);

        for (int i = 0; i < 4; i++) {
            form.getColumnConstraints().add(column);
        }

        VBox formPanel = new VBox(16, formTitle, form);
        formPanel.getStyleClass().add("dashboard-panel");

        // Crew table
        Label tableTitle = new Label("Registered Crew");
        tableTitle.getStyleClass().add("section-title");

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> refreshData());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox tableHeader = new HBox(
                12,
                tableTitle,
                spacer,
                countLabel,
                refreshButton
        );

        tableHeader.setAlignment(Pos.CENTER_LEFT);

        createTableColumns();

        VBox tablePanel = new VBox(
                15,
                tableHeader,
                table
        );

        tablePanel.getStyleClass().add("dashboard-panel");

        VBox.setVgrow(tablePanel, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                heading,
                formPanel,
                tablePanel
        );

        refreshData();
    }

    private void createTableColumns() {

        TableColumn<CrewMember, String> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getId())
                )
        );

        TableColumn<CrewMember, String> nameColumn =
                new TableColumn<>("Name");

        nameColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getName()
                )
        );

        TableColumn<CrewMember, String> ageColumn =
                new TableColumn<>("Age");

        ageColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getAge())
                )
        );

        TableColumn<CrewMember, String> genderColumn =
                new TableColumn<>("Gender");

        genderColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getGender())
                )
        );

        TableColumn<CrewMember, String> heightColumn =
                new TableColumn<>("Height");

        heightColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getHeight() + " cm"
                )
        );

        TableColumn<CrewMember, String> weightColumn =
                new TableColumn<>("Weight");

        weightColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getWeight() + " kg"
                )
        );

        TableColumn<CrewMember, String> positionColumn =
                new TableColumn<>("Position");

        positionColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getPosition()
                )
        );

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                ageColumn,
                genderColumn,
                heightColumn,
                weightColumn,
                positionColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPlaceholder(
                new Label("No crew members registered")
        );
    }

    private void addCrewMember() {

        try {

            String name = nameField.getText().trim();

            int age = Integer.parseInt(
                    ageField.getText().trim()
            );

            String genderText = genderBox.getValue();

            if (genderText == null) {
                throw new IllegalArgumentException(
                        "Please select gender."
                );
            }

            char gender = genderText.charAt(0);

            double height = Double.parseDouble(
                    heightField.getText().trim()
            );

            double weight = Double.parseDouble(
                    weightField.getText().trim()
            );

            String position = positionField.getText().trim();

            CrewMember member = new CrewMember(
                    name,
                    age,
                    gender,
                    height,
                    weight,
                    position
            );

            repository.save(member);

            clearForm();
            refreshData();

            showMessage(
                    "Success",
                    "Crew member successfully registered."
            );

        } catch (NumberFormatException e) {

            showMessage(
                    "Invalid Input",
                    "Age, height and weight must be valid numbers."
            );

        } catch (IllegalArgumentException e) {

            showMessage(
                    "Invalid Data",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showMessage(
                    "Database Error",
                    "Unable to save crew member."
            );

            e.printStackTrace();
        }
    }

    public void refreshData() {

        try {

            List<CrewMember> members =
                    repository.findAll();

            table.getItems().setAll(members);

            countLabel.setText(
                    members.size() + " crew members"
            );

        } catch (SQLException e) {

            countLabel.setText("Database error");

            showMessage(
                    "Database Error",
                    "Unable to load crew members."
            );

            e.printStackTrace();
        }
    }

    private void clearForm() {

        nameField.clear();
        ageField.clear();
        genderBox.setValue(null);
        heightField.clear();
        weightField.clear();
        positionField.clear();
    }

    private void showMessage(
            String title,
            String message
    ) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
