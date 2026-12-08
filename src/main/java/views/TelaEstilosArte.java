package views;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.bean.EstilosArte;
import model.dao.EstilosArteDAO;
/** Tela Swing escrita em Java; não depende do editor visual. */
public class TelaEstilosArte extends JInternalFrame {
 private final JTextField nome=new JTextField(30);
 private final JTable tabela=new JTable(new DefaultTableModel(new Object[]{"ID","Estilo de arte"},0));
 private final JButton salvar=new JButton("Salvar"),editar=new JButton("Editar"),excluir=new JButton("Excluir"),limpar=new JButton("Limpar"),atualizar=new JButton("Atualizar");
 private final CadastroController<EstilosArte> controle;
 public TelaEstilosArte(){
  super("Estilos de arte",true,true,true,true);
  OrganizacaoTelas.montar(this,OrganizacaoTelas.campos(new String[]{"Nome do estilo"},nome),tabela,"Selecione um registro na tabela para editar ou excluir.",atualizar,limpar,salvar,editar,excluir);
  OrganizacaoTelas.ajustar(this,tabela,700,480);
  EstilosArteDAO dao=new EstilosArteDAO();
  controle=new CadastroController<>(this,tabela,salvar,editar,excluir,dao::read,dao::create,dao::update,dao::destroy,this::ler,v->nome.setText(v.getNomeEstilo()),()->nome.setText(""),v->new Object[]{v.getIdEstilo(),v.getNomeEstilo()});
  salvar.addActionListener(e->controle.salvar(false));editar.addActionListener(e->controle.salvar(true));excluir.addActionListener(e->controle.excluir());limpar.addActionListener(e->controle.limpar());atualizar.addActionListener(e->controle.carregar());controle.carregar();
 }
 private EstilosArte ler(){EstilosArte v=new EstilosArte();if(controle.selecionado()!=null)v.setIdEstilo(controle.selecionado().getIdEstilo());v.setNomeEstilo(nome.getText());return v;}
}


