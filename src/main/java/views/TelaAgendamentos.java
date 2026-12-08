package views;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Validacao;
import model.bean.*;
import model.dao.*;
public class TelaAgendamentos extends JInternalFrame {
 private final JTextField data=new JTextField(20);
 private final JComboBox<Clientes> cliente=new JComboBox<>();
 private final JComboBox<Tatuadores> tatuador=new JComboBox<>();
 private final JComboBox<String> status=new JComboBox<>(AgendamentosDAO.STATUS.toArray(String[]::new));
 private final DefaultListModel<EstilosArte> estilosModel=new DefaultListModel<>();
 private final JList<EstilosArte> estilos=new JList<>(estilosModel);
 private final JTable tabela=new JTable(new DefaultTableModel(new Object[]{"ID","Data e hora","Cliente","Tatuador","Status","Estilos"},0));
 private final JButton salvar=new JButton("Salvar"),editar=new JButton("Editar"),excluir=new JButton("Excluir"),limpar=new JButton("Limpar"),atualizar=new JButton("Atualizar cadastros");
 private final CadastroController<Agendamentos> controle;
 private static final DateTimeFormatter FORMATO=DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
 public TelaAgendamentos(){
  super("Agendamentos de tatuagem",true,true,true,true);
  estilos.setVisibleRowCount(4);estilos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
  OrganizacaoTelas.montar(this,OrganizacaoTelas.campos(new String[]{"Data e hora (dd/MM/aaaa HH:mm)","Cliente","Tatuador","Status","Estilos (Ctrl + clique para vários)"},data,cliente,tatuador,status,new JScrollPane(estilos)),tabela,"Selecione um registro para editar. Use Atualizar cadastros para recarregar as opções.",atualizar,limpar,salvar,editar,excluir);
  OrganizacaoTelas.ajustar(this,tabela,960,650);
  data.setToolTipText("Exemplo: 15/12/2026 14:30");
  AgendamentosDAO dao=new AgendamentosDAO();
  controle=new CadastroController<>(this,tabela,salvar,editar,excluir,dao::read,dao::create,dao::update,dao::destroy,this::ler,this::mostrar,this::limparCampos,v->new Object[]{v.getIdAgendamento(),v.getDataHora().format(FORMATO),v.getCliente(),v.getTatuador(),v.getStatus(),String.join(", ",v.getEstilos().stream().map(EstilosArte::getNomeEstilo).toList())});
  salvar.addActionListener(e->controle.salvar(false));editar.addActionListener(e->controle.salvar(true));excluir.addActionListener(e->controle.excluir());limpar.addActionListener(e->controle.limpar());atualizar.addActionListener(e->carregarCadastros());carregarCadastros();
 }
 private void carregarCadastros(){
  controle.executar(()->new Cadastros(new ClientesDAO().read(),new TatuadoresDAO().read(),new EstilosArteDAO().read()),v->{
   cliente.removeAllItems();for(Clientes c:v.clientes())cliente.addItem(c);
   tatuador.removeAllItems();for(Tatuadores t:v.tatuadores())tatuador.addItem(t);
   estilosModel.clear();for(EstilosArte e:v.estilos())estilosModel.addElement(e);
   controle.carregar();
  });
 }
 private record Cadastros(java.util.List<Clientes> clientes,java.util.List<Tatuadores> tatuadores,java.util.List<EstilosArte> estilos){}
 private Agendamentos ler(){
  Agendamentos a=new Agendamentos();if(controle.selecionado()!=null)a.setIdAgendamento(controle.selecionado().getIdAgendamento());
  a.setDataHora(Validacao.data(data.getText()));a.setCliente((Clientes)cliente.getSelectedItem());a.setTatuador((Tatuadores)tatuador.getSelectedItem());a.setStatus((String)status.getSelectedItem());a.setEstilos(estilos.getSelectedValuesList());AgendamentosDAO.validar(a);return a;
 }
 private void mostrar(Agendamentos a){
  data.setText(a.getDataHora().format(FORMATO));cliente.setSelectedItem(a.getCliente());tatuador.setSelectedItem(a.getTatuador());status.setSelectedItem(a.getStatus());estilos.clearSelection();
  for(int i=0;i<estilosModel.size();i++)if(a.getEstilos().contains(estilosModel.get(i)))estilos.addSelectionInterval(i,i);
 }
 private void limparCampos(){data.setText("");cliente.setSelectedIndex(-1);tatuador.setSelectedIndex(-1);status.setSelectedItem("Agendado");estilos.clearSelection();}
}


