package com.tradedesk.ui;

import com.tradedesk.db.PortfolioDAO;
import com.tradedesk.db.PersistenceObserver;
import com.tradedesk.db.TradeHistoryDAO;
import com.tradedesk.db.UserDAO;
import com.tradedesk.engine.MatchingEngine;
import com.tradedesk.engine.RandomWalkStrategy;
import com.tradedesk.network.MarketMakerBot;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application entry point.
 * Covers Module 1 — Java basics; JavaFX.
 * Owner: Member 1 (Jak)
 */
public class TradeDeskApp extends Application {

    /** Global engine instance shared between UI and (optionally) the network layer. */
    public static MatchingEngine ENGINE;

    @Override
    public void start(Stage primaryStage) {
        // Start the matching engine in its own thread
        ENGINE = new MatchingEngine(new RandomWalkStrategy());

        // Same wiring as TradeServer, so the GUI trades and saves like the server does:
        //  - market maker: gives orders a counterparty (nothing fills with one user otherwise)
        //  - persistence: writes settled trades and registered users' portfolios to MySQL
        //    (it is defensive: if MySQL is down, trading still works in memory)
        MarketMakerBot bot = new MarketMakerBot(ENGINE);
        ENGINE.addObserver(bot);
        ENGINE.addObserver(new PersistenceObserver(
                ENGINE, new TradeHistoryDAO(), new PortfolioDAO(), new UserDAO(), MarketMakerBot.BOT_NAME));

        Thread engineThread = new Thread(ENGINE, "MatchingEngine");
        engineThread.setDaemon(true);
        engineThread.start();
        bot.start();

        // Show login first
        LoginController login = new LoginController(primaryStage);
        login.show();
    }

    @Override
    public void stop() {
        if (ENGINE != null) ENGINE.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
