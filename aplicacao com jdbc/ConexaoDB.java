import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB{
	//o banco de dados pode ser criado automaticamente caso ele nao exista no diretorio
	private static final String URL_JDBC_PADRAO = "jdbc:sqlite:meu_banco_de_dados.db";

	//Metodo conectar padrão
	public static Connection conectar(){
		try{
			return DriverManager.getConnection(URL_JDBC_PADRAO);
		}catch(SQLException e){
			//o objeto err é usado em servidores para 
			System.err.println("Erro ao conectar ai banco de dados: "+ e.getMessage());
			//PRECISO CRIAR UMA VERIFICACAO SE O CONNECTION FOR NULL????????
			return null;
		}
	}
	//Metodo para conectar com url, usuario e senha
	public static Connection conectarGenerico(String url, String usuario, String senha){
		try{
			// ------------------------------------------------------------------------
			//O metodo getConnection está em Overload(sobrecarga) dentro de DriverManager
			//Repare que no try do metodo conectar() ele recebe apenas um argumento
			//isso se deve a existencia de varios metodos com o mesmo nome dentro de DriverManager
			//mas com argumentos diferentes
			// -------------------------------------------------------------------------
			return DriverManager.getConnection(url,usuario,senha);
		}catch(SQLException e){
			System.err.println("Erro ao conectar ao banco de dados: "+e.getMessage());
			return null;
		}
	}
}