import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Servidor {

	private static final int PORTA = 50123;
	private static final Logger LOGGER = Logger.getLogger(Servidor.class.getName());

	public static void main(String[] args) {
		Logger.getLogger("").setLevel(Level.FINE);
		for (java.util.logging.Handler handler : Logger.getLogger("").getHandlers()) {
			handler.setLevel(Level.FINE);
		}

		List<Participante> participantes = new CopyOnWriteArrayList<>();
		ExecutorService poolParticipantes = Executors.newCachedThreadPool();
		ExecutorService fofoqueiro = Executors.newFixedThreadPool(1);

		try (ServerSocket listener = new ServerSocket(PORTA)) {
			LOGGER.log(Level.INFO, "Servidor iniciado na porta {0}", PORTA);
			while (true) {
				Socket socket = listener.accept();
				LOGGER.log(Level.INFO, "Cliente conectado: {0}", socket.getRemoteSocketAddress());
				Participante participante = new Participante(socket, participantes, fofoqueiro);
				participantes.add(participante);
				poolParticipantes.execute(participante);
			}
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "Erro no servidor", e);
		} finally {
			poolParticipantes.shutdown();
			fofoqueiro.shutdown();
		}
	}
}
