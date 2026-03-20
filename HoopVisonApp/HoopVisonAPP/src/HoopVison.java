import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import java.util.ArrayList;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.io.PrintWriter;
import java.io.File;
import javafx.scene.input.KeyCode;

class Play {
    Player p; Team t; int pts; boolean isFoul;
    Play(Player p, Team t, int pts, boolean isFoul) { this.p = p; this.t = t; this.pts = pts; this.isFoul = isFoul; }
}

class Player {
    String name, number;
    int points = 0, fouls = 0;
    boolean isFouledOut = false;
    Player(String name, String number) { this.name = name; this.number = number; }
    void score(int p) { if (!isFouledOut) this.points += p; }
    void commitFoul() { if (fouls < 5) { this.fouls++; if (this.fouls >= 5) isFouledOut = true; } }
    void undoFoul() { if (fouls > 0) { this.fouls--; isFouledOut = false; } }
    @Override public String toString() { return "#" + number + " " + name + (isFouledOut ? " (OUT)" : ""); }
}

class Team {
    String teamName;
    int timeoutsLeft = 5;
    ArrayList<Player> roster = new ArrayList<>();
    Team(String name) { this.teamName = name; }
    int getTotalPoints() {
        int total = 0;
        for (Player p : roster) total += p.points;
        return total;
    }
    void reset() { roster.clear(); timeoutsLeft = 5; }
}

public class HoopVison extends Application {
    private int gameSeconds = 600, shotSeconds = 24;
    private boolean isGamePaused = true;
    private boolean isShotClockPaused = false;
    private Team homeT = new Team("HOME"), awayT = new Team("AWAY");
    private ArrayList<Play> history = new ArrayList<>();

    private Label homeScore = new Label("0"), awayScore = new Label("0");
    private Label homeNameLbl = new Label("HOME"), awayNameLbl = new Label("AWAY");
    private Label homeTOLbl = new Label("T.O: 5"), awayTOLbl = new Label("T.O: 5");
    private Label gameClock = new Label("10:00"), shotClock = new Label("24");
    private TextArea homeRosterDisp = new TextArea(), awayRosterDisp = new TextArea(), gameLog = new TextArea();
    private ComboBox<Player> homePick = new ComboBox<>(), awayPick = new ComboBox<>();

    private Button mainToggleBtn = new Button("START GAME");
    private Button shotClockToggleBtn = new Button("PAUSE SHOT CLOCK");
    private Timeline masterTimeline;

    @Override
    public void start(Stage primaryStage) {
        setupTimeline();

        // --- TOP SCOREBOARD ---
        VBox homeHead = new VBox(-5, homeNameLbl, homeScore, homeTOLbl);
        homeHead.setAlignment(Pos.CENTER);
        homeNameLbl.setStyle("-fx-font-size: 35px; -fx-text-fill: #00d2ff; -fx-font-weight: bold;");
        homeScore.setStyle("-fx-font-size: 110px; -fx-text-fill: #00d2ff; -fx-font-family: 'monospace';");

        VBox awayHead = new VBox(-5, awayNameLbl, awayScore, awayTOLbl);
        awayHead.setAlignment(Pos.CENTER);
        awayNameLbl.setStyle("-fx-font-size: 35px; -fx-text-fill: #f5af19; -fx-font-weight: bold;");
        awayScore.setStyle("-fx-font-size: 110px; -fx-text-fill: #f5af19; -fx-font-family: 'monospace';");

        VBox centerClock = new VBox(0, gameClock, new Label("SHOT CLOCK"), shotClock);
        centerClock.setAlignment(Pos.CENTER);
        gameClock.setStyle("-fx-font-size: 80px; -fx-text-fill: white; -fx-font-family: 'monospace';");
        shotClock.setStyle("-fx-font-size: 50px; -fx-text-fill: #ff4444; -fx-font-family: 'monospace';");

        HBox topRow = new HBox(80, homeHead, centerClock, awayHead);
        topRow.setAlignment(Pos.CENTER);
        topRow.setStyle("-fx-background-color: black; -fx-padding: 30; -fx-border-color: #333; -fx-border-width: 0 0 5 0;");

        // --- SETUP BAR ---
        TextField tIn = new TextField(); tIn.setPromptText("Mins"); tIn.setPrefWidth(50);
        Button setT = new Button("Set Clock");
        setT.setOnAction(e -> { try{ gameSeconds = Integer.parseInt(tIn.getText())*60; updateLabels(); }catch(Exception ex){} });

        HBox setupRow = new HBox(15, createNameEditor(homeT, homeNameLbl), createNameEditor(awayT, awayNameLbl), new HBox(2, tIn, setT), createExportBtn(), createResetBtn());
        setupRow.setAlignment(Pos.CENTER);
        setupRow.setStyle("-fx-background-color: #222; -fx-padding: 10;");

        // --- BODY ---
        HBox bodyRow = new HBox(25, createRosterBox(homeT, homeRosterDisp, homePick, "#00d2ff"), createCenterConsole(), createRosterBox(awayT, awayRosterDisp, awayPick, "#f5af19"));
        bodyRow.setAlignment(Pos.CENTER);
        bodyRow.setStyle("-fx-background-color: #0d0d0d; -fx-padding: 20;");

        Scene scene = new Scene(new VBox(topRow, setupRow, bodyRow), 1350, 950);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE) toggleGameClock();
            if (e.getCode() == KeyCode.R) { shotSeconds = 24; updateLabels(); }
        });

        primaryStage.setTitle("HoopVison Arena Ultimate");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setupTimeline() {
        masterTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if(!isGamePaused) {
                if(gameSeconds > 0) gameSeconds--;
                if(!isShotClockPaused && shotSeconds > 0) shotSeconds--;
                updateLabels();
            }
        }));
        masterTimeline.setCycleCount(Timeline.INDEFINITE);
    }

    private VBox createCenterConsole() {
        mainToggleBtn.setPrefSize(220, 45);
        mainToggleBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        mainToggleBtn.setOnAction(e -> toggleGameClock());

        shotClockToggleBtn.setPrefSize(220, 35);
        shotClockToggleBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        shotClockToggleBtn.setOnAction(e -> toggleShotClockOnly());

        Button resetShot = new Button("RESET SHOT CLOCK (R)");
        resetShot.setPrefSize(220, 35);
        resetShot.setOnAction(e -> { shotSeconds = 24; updateLabels(); });

        Button undo = new Button("UNDO LAST ACTION");
        undo.setPrefSize(220, 35);
        undo.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        undo.setOnAction(e -> undoLastPlay());

        gameLog.setPrefSize(250, 250); gameLog.setEditable(false);
        gameLog.setStyle("-fx-control-inner-background: #000; -fx-text-fill: #00FF41;");

        VBox v = new VBox(10, mainToggleBtn, shotClockToggleBtn, resetShot, undo, new Label("LOG"), gameLog);
        v.setAlignment(Pos.CENTER);
        return v;
    }

    private void toggleGameClock() {
        isGamePaused = !isGamePaused;
        if (isGamePaused) {
            masterTimeline.pause();
            mainToggleBtn.setText("RESUME GAME");
            mainToggleBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        } else {
            masterTimeline.play();
            mainToggleBtn.setText("PAUSE GAME");
            mainToggleBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        }
    }

    private void toggleShotClockOnly() {
        isShotClockPaused = !isShotClockPaused;
        if (isShotClockPaused) {
            shotClockToggleBtn.setText("RESUME SHOT CLOCK");
            shotClockToggleBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        } else {
            shotClockToggleBtn.setText("PAUSE SHOT CLOCK");
            shotClockToggleBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        }
    }

    private void undoLastPlay() {
        if (!history.isEmpty()) {
            Play last = history.remove(history.size() - 1);
            if (last.isFoul) last.p.undoFoul();
            else last.p.points -= last.pts;
            addToLog("UNDO: Last action cleared.");
            updateDisplay();
            homePick.getItems().setAll(homeT.roster); awayPick.getItems().setAll(awayT.roster);
        }
    }

    private VBox createRosterBox(Team t, TextArea area, ComboBox<Player> pick, String color) {
        TextField nIn = new TextField(); nIn.setPromptText("#"); nIn.setPrefWidth(45);
        TextField nmIn = new TextField(); nmIn.setPromptText("Name");
        Button add = new Button("ADD");
        add.setOnAction(e -> { if(!nmIn.getText().isEmpty()){ t.roster.add(new Player(nmIn.getText(), nIn.getText())); pick.getItems().setAll(t.roster); updateDisplay(); nmIn.clear(); nIn.clear(); }});

        area.setPrefSize(420, 300); area.setEditable(false);
        area.setStyle("-fx-control-inner-background: #111; -fx-text-fill: white; -fx-border-color: "+color+";");

        HBox btns = new HBox(10, createActionBtn("+2", t, 2, pick, color), createActionBtn("+3", t, 3, pick, color), createActionBtn("FOUL", t, 0, pick, "#ff4444"));
        btns.setAlignment(Pos.CENTER);

        Button to = new Button("TIMEOUT"); to.setOnAction(e->{if(t.timeoutsLeft>0){t.timeoutsLeft--; updateDisplay();}});

        return new VBox(10, new HBox(5, nIn, nmIn, add), area, pick, btns, to);
    }

    private Button createActionBtn(String txt, Team t, int pts, ComboBox<Player> pick, String color) {
        Button b = new Button(txt); b.setPrefWidth(70);
        b.setStyle("-fx-background-color: transparent; -fx-border-color: "+color+"; -fx-text-fill: white;");
        b.setOnAction(e -> {
            Player p = pick.getValue();
            if(p != null) {
                if(pts > 0 && !p.isFouledOut) { p.score(pts); history.add(new Play(p, t, pts, false)); addToLog(p.name + " +" + pts); }
                else if (pts == 0) { p.commitFoul(); history.add(new Play(p, t, 0, true)); addToLog(p.name + " FOUL"); }
                updateDisplay(); pick.getItems().setAll(t.roster);
            }
        });
        return b;
    }

    private void updateDisplay() {
        homeScore.setText(String.valueOf(homeT.getTotalPoints())); awayScore.setText(String.valueOf(awayT.getTotalPoints()));
        homeTOLbl.setText("T.O: " + homeT.timeoutsLeft); awayTOLbl.setText("T.O: " + awayT.timeoutsLeft);
        homeRosterDisp.setText(formatStats(homeT)); awayRosterDisp.setText(formatStats(awayT));
    }

    private String formatStats(Team t) {
        StringBuilder sb = new StringBuilder(String.format("%-4s %-12s %-4s %-4s\n", "NO", "NAME", "PTS", "FLS"));
        for (Player p : t.roster) sb.append(String.format("%-4s %-12s %-4d %-4d %s\n", "#"+p.number, p.name, p.points, p.fouls, p.isFouledOut ? "[OUT]":""));
        return sb.toString();
    }

    private void updateLabels() {
        gameClock.setText(String.format("%02d:%02d", gameSeconds/60, gameSeconds%60));
        shotClock.setText(String.format("%02d", shotSeconds));
    }

    private void addToLog(String m) { gameLog.appendText("["+LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))+"] "+m+"\n"); }
    private HBox createNameEditor(Team t, Label l) { TextField f = new TextField(); Button b = new Button("Set"); b.setOnAction(e->{if(!f.getText().isEmpty()){t.teamName=f.getText().toUpperCase(); l.setText(t.teamName);}}); return new HBox(2, f, b); }
    private Button createExportBtn() { Button b = new Button("EXPORT"); b.setOnAction(e->{try(PrintWriter w = new PrintWriter(new File("Report.txt"))){w.println(gameLog.getText());}catch(Exception ex){}}); return b; }
    private Button createResetBtn() { Button b = new Button("RESET"); b.setOnAction(e->{homeT.reset(); awayT.reset(); history.clear(); updateDisplay();}); return b; }

    public static void main(String[] args) { launch(args); }
}