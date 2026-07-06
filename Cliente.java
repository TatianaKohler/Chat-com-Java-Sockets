import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Cliente {

	private static final int PORTA = 50123;
	private static final String COMANDO_SAIR = "##sair##";
	private static final Logger LOGGER = Logger.getLogger(Cliente.class.getName());

	private final Socket socket;
	private final Scanner entrada;
	private final PrintWriter saida;
	private final String apelido;

	private JTextArea areaMensagens;
	private JTextArea areaDigitacao;

	public Cliente(String ip, String apelido) throws IOException {
		this.apelido = apelido;
		this.socket = new Socket(ip, PORTA);
		this.entrada = new Scanner(socket.getInputStream());
		this.saida = new PrintWriter(socket.getOutputStream(), true);
		saida.println(apelido);
		LOGGER.log(Level.INFO, "Conectado ao servidor {0} como {1}", new Object[] { ip, apelido });
	}

	public static void main(String[] args) {
		if (args.length != 2) {
			LOGGER.log(Level.SEVERE, "Uso: java aula11.chat.Cliente <ip> <apelido>");
			return;
		}
		try {
			Cliente cliente = new Cliente(args[0], args[1]);
			SwingUtilities.invokeLater(cliente::montarJanela);
			cliente.receber();
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "Erro ao conectar ao servidor", e);
		}
	}

	private void montarJanela() {
		JFrame janela = new JFrame(apelido);
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		janela.setSize(400, 400);

		areaMensagens = new JTextArea();
		areaMensagens.setEditable(false);
		areaDigitacao = new JTextArea(3, 20);

		JButton botaoEnviar = new JButton("Send");
		botaoEnviar.addActionListener(e -> enviarMensagem());

		JPanel painelInferior = new JPanel(new BorderLayout());
		painelInferior.add(new JScrollPane(areaDigitacao), BorderLayout.CENTER);
		painelInferior.add(botaoEnviar, BorderLayout.EAST);

		janela.setLayout(new BorderLayout());
		janela.add(new JScrollPane(areaMensagens), BorderLayout.CENTER);
		janela.add(painelInferior, BorderLayout.SOUTH);

		janela.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				encerrar();
			}
		});

		janela.setVisible(true);
	}

	private void enviarMensagem() {
		String texto = areaDigitacao.getText().trim();
		if (!texto.isEmpty()) {
			saida.println(texto);
			LOGGER.log(Level.FINE, "Mensagem enviada ao servidor: {0}", texto);
			areaDigitacao.setText("");
		}
	}

	private void receber() {
		try {
			while (entrada.hasNextLine()) {
				String mensagem = entrada.nextLine();
				LOGGER.log(Level.FINE, "Mensagem recebida do servidor: {0}", mensagem);
				SwingUtilities.invokeLater(() -> areaMensagens.append(mensagem + "\n"));
			}
		} catch (Exception e) {
			LOGGER.log(Level.SEVERE, "Erro ao receber mensagens", e);
		}
	}

	private void encerrar() {
		try {
			saida.println(COMANDO_SAIR);
			LOGGER.log(Level.INFO, "Encerrando cliente {0}", apelido);
			entrada.close();
			saida.close();
			socket.close();
		} catch (IOException e) {
			LOGGER.log(Level.SEVERE, "Erro ao encerrar cliente", e);
		}
		System.exit(0);
	}
}
