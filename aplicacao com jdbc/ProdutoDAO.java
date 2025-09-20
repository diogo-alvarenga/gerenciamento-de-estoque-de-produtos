import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO{
	private final Connection CONEXAO_DB;

	//Construtor que inicializa a conexao com o banco de dados
	public ProdutoDAO(Connection conexao){
		this.CONEXAO_DB = conexao;
	}

	//Metodo para inserir um novo produto no banco de dados

	public void inserir(Produto produto){
		String sql = "INSERT INTO produtos(nome_produto, quantidade, preco, status) VALUES (?,"+
		"?,?,?)";
		try(PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)){
			//o 1 seria o nome_produto, o 2 seria quantidade, 3 preco, 4 status..
			//referente a ordem da String sql
			stmt.setString(1,produto.getNome());
			stmt.setInt(2,produto.getQuantidade());
			stmt.setDouble(3, produto.getPreco());//prepara a query(adiciona dados nos "?")
			stmt.setString(4,produto.getStatus());
			stmt.executeUpdate();//executa a query
		}catch(SQLException e){
			System.err.println("Erro ao inserir produto: "+e.getMessage());
		}
	}

	//Metodo para exluir todos os produtos do banco
	public void excluirTodos(){
		String sql = "DELETE FROM produtos";
		try(PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)){
			stmt.executeUpdate();
		}catch(SQLException e){
			System.err.println("Erro ao exluir todos os produtos: "+ e.getMessage());
		}
	}

	//metodo para consultar por id
	public Produto consultarPorId(int id){
		String sql = "SELECT * FROM produtos WHERE id_produto = ?";
		try(PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)){
			stmt.setInt(1,id);//definindo o parametro do id antes de executar a consulta
			try(ResultSet rs = stmt.executeQuery()){
				if(rs.next()){
					Produto produto = new Produto();
					produto.setId(rs.getInt("id_produto"));
					produto.setNome(rs.getString("nome_produto"));
					produto.setQuantidade(rs.getInt("quantidade"));
					produto.setPreco(rs.getDouble("preco"));
					produto.setStatus(rs.getString("status"));
					return produto;
				}
			}
		}catch(SQLException e){
			System.err.println("Erro ao consultar produto por id: "+ e.getMessage());
		}
		return null;//so retorna se nao entrar no if e nem no catch
			/*Por que enviar null?
				o metodo diz que precisa retornar um objeto Produto, e existe a
				possibilidade de nao ser encontrado o id
				o CATCH so funciona em caso de excessao, entao é inutil no caso
				ai precisa obrigatoriamente retornar algo(null)*/
		
	}

	//Metodo para atualizar as informacoes de um produto no banco de dados
	public void atualizar(Produto produto){
		String sql = "UPDATE produtos SET nome_produto = ?, quantidade =?,preco =?,"+
		"status =? WHERE id_produto =?";

			try(PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)){
				stmt.setString(1,produto.getNome());
				stmt.setInt(2,produto.getQuantidade());
				stmt.setDouble(3,produto.getPreco());
				stmt.setString(4, produto.getStatus());
				stmt.setInt(5, produto.getId());
				stmt.executeUpdate();//atualiza(executa a query)
			}catch(SQLException e){
				System.err.println("Erro ao atualizar produto: "+ e.getMessage());
			}
	}

	//Metodo para excluir produto pelo id
	public void excluir(int id){
		String sql = "DELETE FROM produtos WHERE id_produto = ?";
		try(PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql)){
			stmt.setInt(1,id);
			stmt.executeUpdate();
		}catch(SQLException e){
			System.err.println("Erro ao excluir produto: "+ e.getMessage());
		}
	}

	//metodo para listar todos os produtos do banco de dados
	public List<Produto> listarTodos(){
		List<Produto> produtos = new ArrayList<>();
		String sql = "SELECT * FROM produtos";
		try(PreparedStatement stmt = CONEXAO_DB.prepareStatement(sql);
			ResultSet rs = stmt.executeQuery()){
			while(rs.next()){//enquanto existir resultado dentro do resultset
				Produto produto = new Produto();
				produto.setId(rs.getInt("id_produto"));
				produto.setNome(rs.getString("nome_produto"));
				produto.setQuantidade(rs.getInt("quantidade"));
				produto.setPreco(rs.getDouble("preco"));
				produto.setStatus(rs.getString("status"));
				produtos.add(produto);//coloca na List
			}
		}catch(SQLException e){
			System.err.println("Erro ao listar produtos: "+ e.getMessage());
		}
		return produtos;
	}
}