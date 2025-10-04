package com.aerosense.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class OrderSuccessful  {

    Stage orderStage;
    Scene orderScene;
    
    
    public void createOrderSuccessfulPage() {
        
        BorderPane root = new BorderPane();
        root.setTop(createHeader());

        VBox contentSection = new VBox(30);
        contentSection.getChildren().addAll(createContent(), createMainContent());
        contentSection.setPadding(new Insets(20));
        contentSection.setStyle("-fx-background-color: linear-gradient(to bottom right, #e6f5ec, #eef4fc);");

        ScrollPane scrollPane = new ScrollPane(contentSection);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #e6f5ec, #eef4fc);");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        root.setCenter(scrollPane);
        
        // VBox vbox =new VBox(CheckOut.createCheckoutUI());
        // vbox.setMaxSize(700,400);

        // VBox order = new VBox(OrderAvailability.createOrderAvailability());
        // order.setMaxSize(700,400);

        // VBox add = new VBox(AddProduct.createAddProduct());
        // order.setMaxSize(700,400);

        
        // vbox.setAlignment(Pos.CENTER);
    //     Scene sc = new Scene(scrollPane, 1350, 800);
    //     primaryStage.setTitle("Order Confirmation");
    //     primaryStage.setScene(sc);
    //     primaryStage.show();
     }

    private HBox createHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setSpacing(20);
        header.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(" ");
        Label title = new Label("Order Confirmed! ✅");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        title.setTextFill(Color.BLACK);

        HBox leftbox = new HBox(10, icon, title);
        leftbox.setAlignment(Pos.CENTER_LEFT);

        Label dashboard = new Label(" 🏠 Back To Dashboard");
        dashboard.setTextFill(Color.BLACK);
        dashboard.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Region spaceRegion = new Region();
        HBox.setHgrow(spaceRegion, Priority.ALWAYS);
        HBox.setMargin(spaceRegion, new Insets(0, 20, 0, 20));
        spaceRegion.setPrefWidth(20);
        spaceRegion.setStyle("-fx-background-color: transparent;");

        header.getChildren().addAll(leftbox, spaceRegion, dashboard);
        header.setStyle("-fx-background-color: linear-gradient(to right, #16a34a, #178582, #2563eb);");

        return header;
    }

    private VBox createContent() {
        VBox centerBox = new VBox();
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(40, 20, 20, 20));
        centerBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #e6f5ec, #eef4fc);");


        Label title = new Label("Order Confirmed! 🎉");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        title.setTextFill(Color.BLACK);

        Label msg = new Label("Thank you for your Purchase!");
        msg.setStyle("-fx-font-size: 16px;");
        msg.setTextFill(Color.GRAY);

        Button orderId = new Button("Order #ARS-123456");
        orderId.setStyle("-fx-background-color: linear-gradient(to right, #22c55e, #3b82f6); -fx-text-fill: white; -fx-background-radius: 20px; -fx-padding: 12 24; -fx-font-size: 14px; -fx-font-weight: bold;");

        centerBox.getChildren().addAll(title, msg, orderId);
        return centerBox;
    }

    private HBox createMainContent() {
        HBox mainContent = new HBox(20);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(10));

        VBox leftcard = new VBox(20);
        leftcard.setPadding(new Insets(20));
        leftcard.getChildren().addAll(createOrderStatusCard(),createDeliveryInfoCard(),createOrderItemsCard());

        VBox rightcard = new VBox(20);
        rightcard.setMaxHeight(1200);
        rightcard.setPadding(new Insets(20));
        rightcard.getChildren().addAll(createOrderSummaryCard());

        mainContent.getChildren().addAll(leftcard, rightcard);
        return mainContent;
    }

    private VBox createOrderStatusCard() {
        VBox card = createCard("Order Status"); 
        card.setPrefHeight(200);
        card.setPrefWidth(500); 

        HBox confirmRow = new HBox(10);
        Region greenDot = new Region();
        greenDot.setPrefSize(10, 10);
        greenDot.setStyle("-fx-background-radius: 5px; -fx-background-color: #22c55e; -fx-min-width: 10px; -fx-min-height: 10px; -fx-max-width: 10px; -fx-max-height: 10px;");
        Label Confirm = new Label("Order Confirmed");
        Confirm.setTextFill(Color.GREEN);
        Confirm.setStyle("-fx-text-fill: green;");

        confirmRow.setAlignment(Pos.CENTER_LEFT);
        confirmRow.setSpacing(6);
        confirmRow.getChildren().addAll(greenDot,Confirm);

        HBox ProcesRow = new HBox(10);
        Region orangeDot = new Region();
        orangeDot.setPrefSize(10, 10);
        orangeDot.setStyle("-fx-background-radius: 5px; -fx-background-color: #e38249ff; -fx-min-width: 10px; -fx-min-height: 10px; -fx-max-width: 10px; -fx-max-height: 10px;");
        Label Process = new Label("Processing");
        Process.setStyle("-fx-text-fill: orange;");
        ProcesRow.setAlignment(Pos.CENTER_LEFT);
        ProcesRow.setSpacing(6);
        ProcesRow.getChildren().addAll(orangeDot,Process);

        HBox ShippingRow = new HBox(10);
        Region grayDot = new Region();
        grayDot.setPrefSize(10, 10);
        grayDot.setStyle("-fx-background-radius: 5px; -fx-background-color: #545252ff; -fx-min-width: 10px; -fx-min-height: 10px; -fx-max-width: 10px; -fx-max-height: 10px;");
        Label Shipping = new Label("Shipping");
        
        ShippingRow.setAlignment(Pos.CENTER_LEFT);
        ShippingRow.setSpacing(6);
        ShippingRow.getChildren().addAll(grayDot,Shipping); 

        HBox DeliverRow = new HBox(10);
        Region blueDot = new Region();
        blueDot.setPrefSize(10, 10);
        blueDot.setStyle("-fx-background-radius: 5px; -fx-background-color: #545252ff; -fx-min-width: 10px; -fx-min-height: 10px; -fx-max-width: 10px; -fx-max-height: 10px;");
        DeliverRow.setAlignment(Pos.CENTER_LEFT);
        DeliverRow.setSpacing(6);
        Label Deliver = new Label("Delivered");
        Deliver.setTextFill(Color.BLUE);
        DeliverRow.getChildren().addAll(blueDot,Deliver);
        VBox list = new VBox(10,confirmRow,ProcesRow,ShippingRow,DeliverRow);
        list.setStyle("-fx-font-size: 15");
        
        card.getChildren().add(list);
        return card;
    }

    private VBox createDeliveryInfoCard() {
        VBox card = createCard("Delivery Information");
        card.setPrefHeight(200);
        card.setPrefWidth(500);

        Label address = new Label("Delivery Address: ");
        address.setStyle("-fx-font-weight:Bold; -fx-font-size: 15");
        Label address2 = new Label("123 Main Street, City, State 12345");
        address2.setStyle("-fx-font-size: 14; -fx-text-fill: gray;");

        Label deliver = new Label("Estimated Delivery: ");
        deliver.setStyle("-fx-font-weight:Bold; -fx-font-size: 15");
        Label deliver2 = new Label("07/09/2025");
        deliver2.setStyle("-fx-font-size: 14; -fx-text-fill: gray;");

        Label Time = new Label("Delivery Time");
        Time.setStyle("-fx-font-weight:Bold; -fx-font-size: 15");
        Label Time2 = new Label("Standard(1-2 Bussiness days)");
        Time2.setStyle("-fx-font-size: 14; -fx-text-fill: gray;");
        
        card.getChildren().addAll(address,address2,deliver,deliver2,Time,Time2);
        return card;
    }

    private VBox createOrderItemsCard() {
    VBox card = new VBox(15);
    card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 4);");

    Label title = new Label("Order Items");
    title.setFont(Font.font("System", FontWeight.BOLD, 20));
    title.setTextFill(Color.web("#222"));

    VBox itemsList = new VBox(15);
    itemsList.getChildren().addAll(
        createItemRow(" ", "HEPA Air Purifier Pro", 1, 199.99),
        createItemRow(" ", "N95 Respiratory Masks (50 pack)", 2, 99.98)
    );

    card.getChildren().addAll(title, itemsList);
    return card;
}

private HBox createItemRow(String emoji, String itemName, int quantity, double price) {
    HBox row = new HBox(15);
    row.setPadding(new Insets(10));
    row.setAlignment(Pos.CENTER_LEFT);
    row.setStyle("-fx-background-color: #f9f9f9; -fx-background-radius: 10;");

    // Image or Emoji Label
    Label imageLabel = new Label(emoji);
    imageLabel.setFont(Font.font(28));

    // Name & Quantity
    VBox nameQuantityBox = new VBox(4);
    Label nameLabel = new Label(itemName);
    nameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
    Label quantityLabel = new Label("Quantity: " + quantity);
    quantityLabel.setFont(Font.font("System", FontWeight.NORMAL, 13));
    quantityLabel.setTextFill(Color.GRAY);
    nameQuantityBox.getChildren().addAll(nameLabel, quantityLabel);

    // Price
    Label priceLabel = new Label(String.format("₹%.2f", price));
    priceLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
    priceLabel.setStyle("-fx-text-fill: #2ecc71;");
    // Spacer
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    row.getChildren().addAll(imageLabel, nameQuantityBox, spacer, priceLabel);
    return row;
}


    private VBox createOrderSummaryCard() {
        VBox card = createCard("Order Summary");
        card.setPrefHeight(550);
        card.setPrefWidth(250);
        card.setAlignment(Pos.TOP_CENTER);

        Label subTotal = new Label("SubTotal :");
        Label Delivery = new Label("Deliver :");
        Label Tax = new Label("Tax :");
        VBox leftBox = new VBox(10,subTotal,Delivery,Tax);
        leftBox.setAlignment(Pos.CENTER_LEFT);
        leftBox.setStyle("-fx-font-size: 15");

        Label sT = new Label("₹399.77");
        Label Del = new Label("Free");
        Label tax = new Label("₹31.91");
        VBox rightBox = new VBox(10,sT,Del,tax);
        rightBox.setAlignment(Pos.CENTER_RIGHT);
        rightBox.setStyle("-fx-font-size: 15");

        HBox values = new HBox(50,leftBox,rightBox);
        values.setAlignment(Pos.CENTER);

        Separator divider = new Separator();
        divider.setPrefWidth(50); // Set width to match card width
        divider.setStyle("-fx-background-color: #e0e0e0;");
        //divider.setMaxWidth(Double.MAX_VALUE);

        Label total = new Label("Total");
        total.setStyle("-fx-font-weight: bold; -fx-font-size: 18");
        VBox.setVgrow(total, Priority.ALWAYS);
        VBox left = new VBox(10,total);
        left.setAlignment(Pos.CENTER_LEFT);

        Label Amt = new Label("₹435.91");
        Amt.setStyle("-fx-font-weight: bold; -fx-font-size: 18;-fx-text-fill: green;");
        VBox right = new VBox(10,Amt);
        right.setAlignment(Pos.CENTER_RIGHT);
        VBox.setVgrow(Amt, Priority.ALWAYS);

        Amt.setAlignment(Pos.CENTER_RIGHT);

        HBox totalBox = new HBox(60,divider, left, right);
        totalBox.setAlignment(Pos.CENTER);
        
         
        String trackUnicode = "\uD83D\uDCE6 Track Order";
        Button TrackBtn = new Button(trackUnicode);
        TrackBtn.setStyle("-fx-background-color: linear-gradient(to right, #c881f1ff, #810f90ff); -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold;");
        TrackBtn.setMaxWidth(200);
        TrackBtn.setAlignment(Pos.CENTER);
        TrackBtn.setOnAction(event -> {

                 });
        TrackBtn.setOnMouseEntered(event -> {
            TrackBtn.setScaleX(1.1);
            TrackBtn.setScaleY(1.1);
        }); 

        TrackBtn.setOnMouseExited(event -> {
            TrackBtn.setScaleX(1.0);
            TrackBtn.setScaleY(1.0);
        });
        

        Button Download = new Button("⬇ Download Receipt");
        Download.setStyle("-fx-text-fill: Black; -fx-font-size: 16; -fx-font-familry:Arial; -fx-background-color: transparent; -fx-border-radius: 3; -fx-border-width: 0.2;-fx-border-color: black; ");
        Download.setMaxWidth(200);
        Download.setAlignment(Pos.CENTER);
        Download.setOnAction(event->{

        });
        Download.setOnMouseEntered(event->{
            Download.setScaleX(1.1);
            Download.setScaleY(1.1);
        });
        Download.setOnMouseExited(event->{
            Download.setScaleX(1.0);
            Download.setScaleY(1.0);
        });

        Button Shopping = new Button("Continue Shopping");
        Shopping.setStyle("-fx-text-fill: Black; -fx-font-size: 16; -fx-background-color: transparent; -fx-border-radius: 3; -fx-border-width: 0.1;-fx-border-color: black; ");
        Shopping.setMaxWidth(200);
        Shopping.setAlignment(Pos.CENTER);
        Shopping.setOnAction(event->{

        });
        Shopping.setOnMouseEntered(event->{
            Shopping.setScaleX(1.1);
            Shopping.setScaleY(1.1);
        });
        Shopping.setOnMouseExited(event->{
            Shopping.setScaleX(1.0);
            Shopping.setScaleY(1.0);
        });
        // Need Help Card
        VBox needHelpCard = new VBox(10);
        needHelpCard.setPrefWidth(250);
        needHelpCard.setPrefHeight(200);
        needHelpCard.setMaxHeight(200);
        needHelpCard.setPadding(new Insets(15));
        needHelpCard.setStyle("-fx-background-color: #f3f6fd; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.04), 4, 0, 0, 2);");
        needHelpCard.setAlignment(Pos.CENTER);

        Label needHelpTitle = new Label("Need Help?");
        needHelpTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: black;");

        Label helpMsg = new Label("Contact our support team \nif you have any questions \nabout your order.");
        helpMsg.setStyle("-fx-font-size: 13px; -fx-text-fill: #444;");

        Button contactBtn = new Button("Contact Us");
        contactBtn.setStyle("-fx-text-fill: black; -fx-font-size: 15px; -fx-background-color: transparent; -fx-border-radius: 3; -fx-border-width: 0.1; -fx-border-color: black;-fx-font-weight: bold;");
        contactBtn.setMaxWidth(120);
        contactBtn.setOnAction(event -> {
            // Add contact action here
        });
        contactBtn.setOnMouseEntered(event -> {
            contactBtn.setScaleX(1.08);
            contactBtn.setScaleY(1.08);
        });
        contactBtn.setOnMouseExited(event -> {
            contactBtn.setScaleX(1.0);
            contactBtn.setScaleY(1.0);
        });

        needHelpCard.getChildren().addAll(needHelpTitle, helpMsg, contactBtn);

        card.getChildren().addAll(values,divider,totalBox, TrackBtn, Download,Shopping,needHelpCard);
        return card;
    }

    private VBox createCard(String titleText) {
        VBox card = new VBox();
        card.setPadding(new Insets(20));
        card.setSpacing(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 8, 0, 0, 4);");
        card.setPrefWidth(400);

        

        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        card.getChildren().add(title);
       // card.setStyle("-fx-background-color: linear-gradient(to right, #22c55e, #c5cbe0ff);");
        return card;
    }


}
