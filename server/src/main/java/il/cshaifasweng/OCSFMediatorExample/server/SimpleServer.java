package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class SimpleServer extends AbstractServer {

	private final Map<ConnectionToClient, Character> players =
			new LinkedHashMap<>();

	private final TicTacToeGame game = new TicTacToeGame();

	private final Random random = new Random();

	public SimpleServer(int port) {
		super(port);
	}

	@Override
	protected synchronized void handleMessageFromClient(
			Object msg, ConnectionToClient client) {

		if (msg instanceof MoveRequest) {
			handleMove((MoveRequest) msg, client);
			return;
		}

		if (msg instanceof String) {

			String request = (String) msg;

			if (request.startsWith("add client")) {
				addPlayer(client);

			} else if (request.startsWith("remove client")) {
				removePlayer(client);

			} else if (request.startsWith("#warning")) {
				sendMessage(client,
						new Warning("Warning from server!"));
			}
		}
	}

	private void addPlayer(ConnectionToClient client) {

		if (players.containsKey(client)) {
			sendState(client, getGameMessage());
			return;
		}

		if (players.size() >= 2) {
			sendMessage(client, new GameState(
					game.getBoard(),
					' ',
					' ',
					false,
					true,
					"Game is full."
			));
			return;
		}

		players.put(client, ' ');

		System.out.println("Player connected. Players: "
				+ players.size());

		if (players.size() == 1) {

			sendState(client,
					"Waiting for another player...");

		} else {

			game.reset();

			char symbol = random.nextBoolean() ? 'X' : 'O';

			for (ConnectionToClient player : players.keySet()) {

				players.put(player, symbol);

				symbol = (symbol == 'X') ? 'O' : 'X';
			}

			broadcastGameState();

			System.out.println("Game started.");
		}
	}

	private void handleMove(MoveRequest move,
							ConnectionToClient client) {

		if (!players.containsKey(client)) {
			return;
		}

		if (players.size() != 2) {
			sendState(client,
					"Waiting for another player...");
			return;
		}

		char symbol = players.get(client);

		boolean valid = game.makeMove(
				move.getRow(),
				move.getCol(),
				symbol
		);

		if (!valid) {
			sendState(client, "Invalid move. "
					+ getGameMessage());
			return;
		}

		System.out.println("Player " + symbol
				+ " selected row " + move.getRow()
				+ ", column " + move.getCol());

		broadcastGameState();
	}

	private String getGameMessage() {

		if (players.size() < 2) {
			return "Waiting for another player...";
		}

		if (game.isGameOver()) {

			if (game.getWinner() == ' ') {
				return "Draw!";
			}

			return "Player " + game.getWinner() + " wins!";
		}

		return "Current turn: " + game.getCurrentTurn();
	}

	private void broadcastGameState() {

		for (ConnectionToClient player : players.keySet()) {
			sendState(player, getGameMessage());
		}
	}

	private void sendState(ConnectionToClient client,
						   String message) {

		Character symbol = players.get(client);

		if (symbol == null) {
			return;
		}

		boolean started = players.size() == 2;

		GameState state = new GameState(
				game.getBoard(),
				symbol,
				started ? game.getCurrentTurn() : ' ',
				started,
				started && game.isGameOver(),
				message
		);

		sendMessage(client, state);
	}

	private void sendMessage(ConnectionToClient client,
							 Object message) {

		try {
			client.sendToClient(message);

		} catch (IOException e) {
			System.err.println("Failed to send message: "
					+ e.getMessage());
		}
	}

	private void removePlayer(ConnectionToClient client) {

		if (players.remove(client) == null) {
			return;
		}

		game.reset();

		players.replaceAll((player, symbol) -> ' ');

		System.out.println("Player disconnected.");

		for (ConnectionToClient player : players.keySet()) {

			sendState(player,
					"Opponent disconnected. Waiting for another player...");
		}
	}

	@Override
	protected synchronized void clientDisconnected(
			ConnectionToClient client) {

		removePlayer(client);
	}

	@Override
	protected synchronized void clientException(
			ConnectionToClient client, Throwable exception) {

		removePlayer(client);
	}
}