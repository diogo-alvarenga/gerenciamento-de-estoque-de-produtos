import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.SQLException;

import javafx.collections.FXCollections;//criar e gerenciar listas que podem ser observadas
import javafx.collections.ObservableList;/*avisa quando algum item muda, ela oberserva se algo
mudou e dispara essa informação*/
import javafx.scene.control.cell.PropertyValueFactory;/*liga os dados dados de um objeto
a coluna de uma tabela, faz a ligacao de um produto ao local dele na tabela*/
import java.util.List;


// java --module-path %PATH_TO_FX% --add-modules javafx.controls ProdutoGUI

public class ProdutoGUI extends Application{
	private ProdutoDAO produtoDAO;
	private ObservableList<Produto> produtos;
	private TableView<Produto> tableView;
	private TextField nomeInput, quantidadeInput, precoInput;
	private ComboBox<String> statusComboBox;
	private Connection conexaoDB;

	public static void main(String[] args){
		launch();
	}

	@Override
	public void start(Stage palco){
		conexaoDB = ConexaoDB.conectar();
		produtoDAO = new ProdutoDAO(conexaoDB);//inicializa o DAO
		produtos = FXCollections.observableArrayList(produtoDAO.listarTodos());//carrega todos os produtos do banco de dados

		palco.setTitle("Gerenciamento de Estoque de Produtos");

		VBox vbox = new VBox();
		vbox.setPadding(new Insets(10,10,10,10));//distancia das bordas
		vbox.setSpacing(10);//distancia entre os componentes

		HBox nomeProdutosBox = new HBox();
		nomeProdutosBox.setSpacing(10);
		Label nomeLabel = new Label("Produto:");
		nomeInput = new TextField();
		nomeProdutosBox.getChildren().addAll(nomeLabel,nomeInput);

		HBox quantidadeBox = new HBox();
		quantidadeBox.setSpacing(10);
		Label quantidadeLabel = new Label("Quantidade:");
		quantidadeInput = new TextField();
		quantidadeBox.getChildren().addAll(quantidadeLabel, quantidadeInput);

		HBox precoBox = new HBox();
		precoBox.setSpacing(10);
		Label precoLabel = new Label("Preco:");
		precoInput = new TextField();
		precoBox.getChildren().addAll(precoLabel, precoInput);

		HBox statusBox = new HBox();
		statusBox.setSpacing(10);
		Label statusLabel = new Label("Status:");
		statusComboBox = new ComboBox<>();
		statusComboBox.getItems().addAll("Estoque Normal", "Estoque Baixo");
		statusBox.getChildren().addAll(statusLabel,statusComboBox);

		Button addButton = new Button("Adicionar");
		addButton.setOnAction(e -> {
			String preco = precoInput.getText().replace(',','.');//substitui virgula por ponto no preco
			Produto produto = new Produto(nomeInput.getText(),
				Integer.parseInt(quantidadeInput.getText()),
				Double.parseDouble(preco),//nao precisa dar getText, porque ja fiz ali em cima
				statusComboBox.getValue());//pega o valor que diz se está em estoque

			produtoDAO.inserir(produto);//insere o novo produto no banco de dados
			produtos.setAll(produtoDAO.listarTodos());//atualiza a lista de produtos na tela
			limparCampos();//limpa os campos de entrada para uma nova digitação
		});

		Button updateButton = new Button("Atualizar");
		updateButton.setOnAction(e -> {
			Produto selectedProduto = tableView.getSelectionModel().getSelectedItem();
			//Obtem o produto selecionado
			if(selectedProduto != null){
				selectedProduto.setNome(nomeInput.getText());
				selectedProduto.setQuantidade(Integer.parseInt(quantidadeInput.getText()));
				String preco = precoInput.getText().replace(",",".");
				selectedProduto.setPreco(Double.parseDouble(preco));
				selectedProduto.setStatus(statusComboBox.getValue());
				produtoDAO.atualizar(selectedProduto);//atualiza o produto no banco de dados
				produtos.setAll(produtoDAO.listarTodos());//atualiza a lista de produtos
				limparCampos();//limpa os campos de entrada


			}

		});

		Button deleteButton = new Button("Excluir");
		deleteButton.getStyleClass().add("button-excluir");
		deleteButton.setOnAction(e -> {
			Produto selectedProduto = tableView.getSelectionModel().getSelectedItem();//obtemo produto selecionado
			if(selectedProduto != null){
				produtoDAO.excluir(selectedProduto.getId());//Excluir o produto do banco de dados
				produtos.setAll(produtoDAO.listarTodos());//atualiza a lista de produtos
				limparCampos();
			}
		});

		//adiciona o botao limpar
		Button clearButton = new Button("Limpar");
		clearButton.getStyleClass().add("button-limpar");
		clearButton.setOnAction(e -> limparCampos());

		tableView = new TableView<>();
		tableView.setItems(produtos);//Define a lista de produtos na tabela
		tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS); //ajusta o tamanho das colunas
		//Linha acima envia uma CONSTANTE que possui o valor dos tamanhos das colunas

		//CRIAÇÂO de objeto List
		List<TableColumn<Produto, ?>> columns = List.of(
			/*Uma lista de colunas de tabela (TableColumn)
			que trabalham com objetos do tipo Produto
			e que mostram algum tipo de dado, mas não se sabe exatamente qual (?).

			 TableColumn<Produto, ?>

			Essa é uma coluna da tabela.
			O Produto é o tipo de objeto que a tabela mostra. Ou seja, cada linha da 
			tabela é um Produto.

			O ? é o tipo de dado que essa coluna mostra para cada produto. Pode ser:

			Integer → para id ou quantidade
			String → para nome ou status
			Double → para preco

			ou qualquer outro tipo…

			Mas como você não sabe ou não se importa com o tipo exato do valor da coluna nesse momento, você usa o ? (curinga).
			*/
			criarColuna("ID", "id"),
			criarColuna("Produto","nome"),
			criarColuna("Quantidade","quantidade"),
			criarColuna("Preço","preco"),
			criarColuna("Status","status")
			/* o java irá colocar o primeiro nome(Produto,Status,Preço etc) como titulo
			da coluna, e o outro nome(nome, quantidade, preco) é o nome do atributo
			que está dentro do objeto Produto(que a List recebe), para ver é so abrir
			a classe Produto que terá esses atributos
			esses atributos ficarão de baixo do titulo correspondente
			*/
		);
		tableView.getColumns().addAll(columns);//adiciona as colunas na tableview


		//Esse codigo irá fazer o texto aparecer nos inputs, quando clico em algum item
		//tabela -> modelo -> item. a cada item, é adicionado um Listener
		//o Listener ouve qualquer mudança que ocorrer, e a cada mudança
		//ele executa a lambda
		tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) ->{
			//obs, oldSelection, newSelection são objetos necessarios para o Listener
			//obs é um observableValue (nao está sendo usado, mas é necessario no argumento)
			//oldSelection é o item anteriormente selecionado na tabela(nao está sendo usado, mas é necessario no argumento)
			//newSelection o item selecionado atualmente
			//a mudança é o item clicado

			if(newSelection != null){// se algo está selecionado
				nomeInput.setText(newSelection.getNome());
				quantidadeInput.setText(String.valueOf(newSelection.getQuantidade()));//valueof converte pra string
				precoInput.setText(String.valueOf(newSelection.getPreco()));
				statusComboBox.setValue(newSelection.getStatus());
			}
		});

		HBox buttonBox = new HBox();
		buttonBox.setSpacing(10);
		buttonBox.getChildren().addAll(addButton,updateButton,deleteButton,clearButton);//Adiciona o botao Limpar no HBox

		vbox.getChildren().addAll(nomeProdutosBox,quantidadeBox,precoBox,statusBox,buttonBox,tableView);//coloca as boxes tudo na vertical

		Scene scene = new Scene(vbox,800,600);
		scene.getStylesheets().add("styles-produtos.css");//adiciona folha css
		palco.setScene(scene);
		palco.show();


	}
	/* 
	O metodo stop é automaticamente chamado quando a aplicacao javafx é encerrada*/
	@Override
	public void stop(){
		try{
			conexaoDB.close();//fecha a conexao com o banco
		}catch(SQLException e){
			System.err.println("Erro ao fechar conexão"+ e.getMessage());
		}
	}

	//metodo que limpa os campos de entrada do formulario
	//esse metodo é chamado apos adicionar, atualizar ou excluir um produto
	//para garantir que os campos de entrada estejam prontos para uma nova entrada

	public void limparCampos(){
		nomeInput.clear();
		quantidadeInput.clear();
		precoInput.clear();
		statusComboBox.setValue(null);
	}

	
	/** cria uma coluna para a tableview
	@param title O titulo da coluna que será exibido no cabeçalho
	@param property A propriedade do objeto Produto que esta coluna deve exibir.
	@return A coluna configurada para a TableView
	*/
	private TableColumn<Produto, String> criarColuna(String title, String property){
		TableColumn<Produto, String> col = new TableColumn<>(title);
		col.setCellValueFactory(new PropertyValueFactory<>(property));//define a propriedade da coluna
		return col;
	}	
}

