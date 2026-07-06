import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServicoMensagem implements Runnable {

	private static final Logger LOGGER = Logger.getLogger(ServicoMensagem.class.getName());
	private static final SimpleDateFormat FORMATO = new SimpleDateFormat("dd/MM/yyyy HH:mm");

	private final String apelido;
	private final String texto;
	private final List<Participante> participantes;

	public ServicoMensagem(String apelido, String texto, List<Participante> participantes) {
		this.apelido = apelido;
		this.texto = texto;
		this.participantes = participantes;
	}

	@Override
	public void run() {
		String mensagem = FORMATO.format(new Date()) + " (" + apelido + ") - " + texto;
		LOGGER.log(Level.FINE, "({0}) - {1}", new Object[] { apelido, texto });
		for (Participante participante : participantes) {
			participante.enviar(mensagem);
		}
	}
}
