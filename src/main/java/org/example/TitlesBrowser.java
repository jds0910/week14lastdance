package org.example;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class TitlesBrowser extends Application {
    private TableView<AuthorBook> table = new TableView<>();
    private TextField searchField = new TextField();

    public static class AuthorBook {
        private String firstName, lastName, isbn, title;

        public AuthorBook(String fn, String ln, String i, String t) {
            this.firstName = fn;
            this.lastName = ln;
            this.isbn = i;
            this.title = t;
        }

        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getIsbn() { return isbn; }
        public String getTitle() { return title; }
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Titles Browser");

        TableColumn<AuthorBook, String> fnCol = new TableColumn<>("First Name");
        fnCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<AuthorBook, String> lnCol = new TableColumn<>("Last Name");
        lnCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<AuthorBook, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<AuthorBook, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(230); // Extra width for book titles

        table.getColumns().addAll(fnCol, lnCol, isbnCol, titleCol);

        searchField.setPromptText("Last-name prefix");
        Button searchBtn = new Button("Search");

        searchBtn.setOnAction(e -> {
            String prefix = searchField.getText();
            loadData(prefix.isEmpty() ? "%" : prefix + "%");
        });

        loadData("%");

        HBox searchBar = new HBox(10, new Label("Search:"), searchField, searchBtn);
        searchBar.setPadding(new Insets(10));

        VBox root = new VBox(10, searchBar, table);
        Scene scene = new Scene(root, 640, 400);
        stage.setScene(scene);
        stage.show();
    }

    private void loadData(String pattern) {
        ObservableList<AuthorBook> list = FXCollections.observableArrayList();

        String sql = "SELECT a.FirstName, a.LastName, t.ISBN, t.Title " +
                "FROM Authors a " +
                "INNER JOIN AuthorISBN ai ON a.AuthorID = ai.AuthorID " +
                "INNER JOIN Titles t ON ai.ISBN = t.ISBN " +
                "WHERE a.LastName LIKE ? " +
                "ORDER BY a.LastName, a.FirstName";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/books", "root", "");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, pattern);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new AuthorBook(
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("ISBN"),
                        rs.getString("Title")
                ));
            }
            table.setItems(list);

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Database Error: " + e.getMessage());
            alert.show();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}