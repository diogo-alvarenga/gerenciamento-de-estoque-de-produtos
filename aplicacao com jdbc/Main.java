import java.sql.Connection;
import java.util.List;
import java.io.File;


// Se o banco ainda não existir, ele será criado automaticamente chamando CriadorTabela.main()

public class Main{
	public static void main(String[] args){
		/*String caminhoBanco = "meu_banco_de_dados.db";
        if (bancoExiste(caminhoBanco)) {
            System.out.println("O banco de dados existe.");
        } else {
            System.out.println("O banco de dados NÃO existe.");
            CriadorTabela.main(args);
        }*/
    	


		try(Connection conexao = ConexaoDB.conectar()){
			ProdutoDAO produtoDAO = new ProdutoDAO(conexao);

			//Lista todos os produtos(deve estar vazio neste ponto)
			mostrarProdutos(produtoDAO);

			//Exemplo de inserção de produtos
			Produto novoProduto1 = new Produto("notebook",10,1999.99, "Em estoque");
			Produto novoProduto2 = new Produto("Smartphone",20,1499.99,"Estoque baixo");
			Produto novoProduto3 = new Produto("Tablet",15, 799.99,"Estoque baixo");

			produtoDAO.inserir(novoProduto1);
			produtoDAO.inserir(novoProduto2);
			produtoDAO.inserir(novoProduto3);

			//Lista todos os produtos apos a inserção
			mostrarProdutos(produtoDAO);

			//Exemplo de consulta por ID(consultando com ID 1)
			Produto produtoConsultado = produtoDAO.consultarPorId(1);
			if(produtoConsultado != null){
				System.out.println("Produto encontrado: "+produtoConsultado.getNome());
			}else{
				System.out.println("Produto não encontrado.");
			}
		}catch(Exception e){
			System.out.println("Erro geral: "+ e.getMessage());
		}
	}


	//Metodo para listar os produtos
	public static void mostrarProdutos(ProdutoDAO produtoDAO){
		List<Produto> todosProdutos = produtoDAO.listarTodos();
		if(todosProdutos.isEmpty()){
			System.out.println("Nenhum produto encontrado");
		}else{
			System.out.println("Lista de produtos: ");
			for(Produto p: todosProdutos){
				System.out.println(p.getId()+": "+p.getNome()+" - "+p.getPreco());
			}
		}
	}

	/*public static boolean bancoExiste(String caminhoArquivo) {
    File arquivo = new File(caminhoArquivo);
    return arquivo.exists() && arquivo.isFile();
    }*/
}