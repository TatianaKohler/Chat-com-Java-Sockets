import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Participante implements Runnable {

	private static final String COMANDO_SAIR = "##sair##";
	private static final Logger LOGGER = Logger.getLogger(Participante.class.getName());

	private final Socket socket;
	private final List<Participante> participantes;
	private final ExecutorService fofoqueiro;
	private String apelido;
	private Scanner entrada;
	private PrintWriter saida;

	public Participante(Socket socket, List<Participante> participantes, ExecutorService fofoqueiro) {
		this.socket = socket;
		this.participantes = participantes;
		this.fofoqueiro = fofoqueiro;
	}

	@Override
	public void run() {
		try {
			entrada = new Scanner(socket.getInputStream());
			saida = new PrintWriter(socket.getOutputStream(), true);
			if (entrada.hasNextLine()) {
				apelido = entrada.nextLine();
				LOGGER.log(Level.INFO, "Participante identificado: {0}", apelido);
			}
			while (entrada.hasNextLine()) {
				String texto = entrada.nextLine();
				if (COMANDO_SAIR.equals(texto)) {
					break;
				}
				LOGGER.log(Level.FINE, "Mensagem recebida de {0}: {1}", new Object[] { apelido, texto });
				fofoqueiro.execute(new ServicoMensagem(apelido, texto, participantes));
			}
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "Erro na comunicacao com " + apelido, e);
		} finally {
			encerrar();
		}
	}

	public void enviar(String mensagem) {
		if (saida != null) {
			saida.println(mensagem);
			LOGGER.log(Level.FINE, "Mensagem enviada para {0}: {1}", new Object[] { apelido, mensagem });
		}
	}

	private void encerrar() {
		participantes.remove(this);
		if (entrada != null) {
			entrada.close();
		}
		if (saida != null) {
			saida.close();
		}
		try {
			socket.close();
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "Erro ao fechar socket de " + apelido, e);
		}
		LOGGER.log(Level.INFO, "Cliente desconectado: {0}", apelido);
	}
}
