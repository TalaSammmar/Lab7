package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;

public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {

		if (msg instanceof GameState) {

			EventBus.getDefault().post(
					new GameStateEvent((GameState) msg)
			);

		} else if (msg instanceof Warning) {

			EventBus.getDefault().post(
					new WarningEvent((Warning) msg)
			);

		} else {
			System.out.println(msg);
		}
	}

	public static SimpleClient configureClient(String host, int port) {
		client = new SimpleClient(host, port);
		return client;
	}

	public static SimpleClient getClient() {

		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}

		return client;
	}
}