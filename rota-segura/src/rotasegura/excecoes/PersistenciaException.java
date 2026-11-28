package rotasegura.excecoes;

/** Falha de acesso ao banco de dados (conexão, SQL, transação, esquema). */
public class PersistenciaException extends RotaSeguraException {
    public PersistenciaException(String mensagem) { super(mensagem); }
    public PersistenciaException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
