
package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

public class PrimaryController {

	@FXML
	private TextField hostField;

	@FXML
	private TextField portField;

	@FXML
	private Button connectButton;

	@FXML
	private VBox connectionPane;

	@FXML
	private VBox gamePane;

	@FXML
	private Label connectionStatus;

	@FXML
	private Label statusLabel;

	@FXML
	private Label symbolLabel;

	@FXML
	private Label turnLabel;

	@FXML
	private GridPane boardGrid;

	private final Button[][] cells = new Button[3][3];

	@FXML
	public void initialize() {

		EventBus.getDefault().register(this);

		hostField.setText("localhost");
		portField.setText("3000");

		gamePane.setVisible(false);
		gamePane.setManaged(false);

		createBoard();
	}

	private void createBoard() {

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {

				final int r = row;
				final int c = col;

				Button button = new Button("");

				button.setPrefSize(100, 100);
				button.setDisable(true);

				button.setStyle(
						"-fx-font-size: 36px;" +
								"-fx-font-weight: bold;"
				);

				button.setOnAction(event -> sendMove(r, c));

				cells[row][col] = button;

				boardGrid.add(button, col, row);
			}
		}
	}

	@FXML
	private void connectToServer() {

		String host = hostField.getText().trim();

		if (host.isEmpty()) {
			connectionStatus.setText(
					"Please enter a server address."
			);
			return;
		}

		int port;

		try {
			port = Integer.parseInt(portField.getText().trim());

			if (port < 1 || port > 65535) {
				throw new NumberFormatException();
			}

		} catch (NumberFormatException e) {

			connectionStatus.setText("Invalid port number.");
			return;
		}

		connectButton.setDisable(true);
		connectionStatus.setText("Connecting...");
		statusLabel.setText("Waiting for another player...");

		Thread connectionThread = new Thread(() -> {

			SimpleClient client =
					SimpleClient.configureClient(host, port);

			try {
				client.openConnection();
				client.sendToServer("add client");

				Platform.runLater(() -> {

					connectionPane.setVisible(false);
					connectionPane.setManaged(false);

					gamePane.setManaged(true);
					gamePane.setVisible(true);
				});

			} catch (IOException e) {

				try {
					client.closeConnection();
				} catch (IOException ignored) {
				}

				Platform.runLater(() -> {

					connectionStatus.setText(
							"Connection failed. Check host and port."
					);

					connectButton.setDisable(false);
				});
			}

		});

		connectionThread.setDaemon(true);
		connectionThread.start();
	}

	private void sendMove(int row, int col) {

		try {
			SimpleClient.getClient().sendToServer(
					new MoveRequest(row, col)
			);

		} catch (IOException e) {

			showServerDisconnected();
		}
	}

	@Subscribe
	public void onGameStateEvent(GameStateEvent event) {

		Platform.runLater(() ->
				updateGame(event.getGameState())
		);
	}

	private void updateGame(GameState state) {

		char[][] board = state.getBoard();

		statusLabel.setText(state.getMessage());

		if (state.getPlayerSymbol() == ' ') {
			symbolLabel.setText("Your symbol: -");
		} else {
			symbolLabel.setText(
					"Your symbol: " + state.getPlayerSymbol()
			);
		}

		if (!state.isGameStarted() || state.isGameOver()) {
			turnLabel.setText(" ");
		} else if (state.getCurrentTurn() == state.getPlayerSymbol()) {
			turnLabel.setText("Your turn");
		} else {
			turnLabel.setText("Opponent's turn");
		}

		boolean myTurn =
				state.isGameStarted()
						&& !state.isGameOver()
						&& state.getCurrentTurn() == state.getPlayerSymbol();

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {

				char symbol = board[row][col];

				Button button = cells[row][col];

				button.setText(
						symbol == ' ' ? "" : String.valueOf(symbol)
				);

				button.setDisable(!myTurn || symbol != ' ');

				String color = symbol == 'X'
						? "#2563EB" : "#DC2626";

				button.setStyle(
						"-fx-font-size: 36px;" +
								"-fx-font-weight: bold;" +
								"-fx-text-fill: " + color + ";" +
								"-fx-opacity: 1;"
				);
			}
		}
	}

	private void disableBoard() {

		for (Button[] row : cells) {
			for (Button button : row) {
				button.setDisable(true);
			}
		}
	}

	@Subscribe
	public void onServerDisconnected(
			SimpleClient.ServerDisconnectedEvent event) {

		Platform.runLater(() -> showServerDisconnected());
	}

	private void showServerDisconnected() {

		statusLabel.setText("Connection to server lost.");
		turnLabel.setText("Disconnected");

		disableBoard();
	}
}
