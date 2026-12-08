package views;
import java.util.*;
import java.util.function.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.dao.CrudDAO;
/** Controlador Swing: JDBC em segundo plano; tabela somente para seleção. */
public final class CadastroController<T> {
 private final JInternalFrame tela;
 private final JTable tabela;
 private final JButton salvar,editar,excluir;
 private final Supplier<List<T>> listar;
 private final Consumer<T> criar,atualizar,remover,mostrar;
 private final Supplier<T> ler;
 private final Runnable limparCampos;
 private final Function<T,Object[]> linha;
 private List<T> registros=new ArrayList<>();
 private T selecionado;
 private boolean ocupado;
 public CadastroController(JInternalFrame tela,JTable tabela,JButton salvar,JButton editar,JButton excluir,Supplier<List<T>> listar,Consumer<T> criar,Consumer<T> atualizar,Consumer<T> remover,Supplier<T> ler,Consumer<T> mostrar,Runnable limparCampos,Function<T,Object[]> linha){
  this.tela=tela;this.tabela=tabela;this.salvar=salvar;this.editar=editar;this.excluir=excluir;this.listar=listar;this.criar=criar;this.atualizar=atualizar;this.remover=remover;this.ler=ler;this.mostrar=mostrar;this.limparCampos=limparCampos;this.linha=linha;
  Object[] nomes=new Object[tabela.getColumnCount()];for(int i=0;i<nomes.length;i++)nomes[i]=tabela.getColumnName(i);
  tabela.setModel(new DefaultTableModel(nomes,0){@Override public boolean isCellEditable(int r,int c){return false;}});
  tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);tabela.setAutoCreateRowSorter(true);
  tabela.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&!ocupado)selecionar();});
  limpar();
 }
 public void carregar(){executar(listar,lista->{registros=lista;DefaultTableModel m=(DefaultTableModel)tabela.getModel();m.setRowCount(0);for(T v:lista)m.addRow(linha.apply(v));limpar();});}
 public void limpar(){if(ocupado)return;selecionado=null;tabela.clearSelection();limparCampos.run();botoes();}
 private void selecionar(){int r=tabela.getSelectedRow();if(r<0){selecionado=null;botoes();return;}selecionado=registros.get(tabela.convertRowIndexToModel(r));mostrar.accept(selecionado);botoes();}
 private void botoes(){salvar.setEnabled(!ocupado&&selecionado==null);editar.setEnabled(!ocupado&&selecionado!=null);excluir.setEnabled(!ocupado&&selecionado!=null);}
 public void salvar(boolean edicao){
  if(ocupado||edicao&&selecionado==null)return;
  try{T valor=ler.get();executar(()->{if(edicao)atualizar.accept(valor);else criar.accept(valor);return true;},ok->{JOptionPane.showMessageDialog(tela,"Registro salvo com sucesso.");carregar();});}
  catch(RuntimeException e){erro(e);}
 }
 public T selecionado(){return selecionado;}
 public void excluir(){
  if(ocupado||selecionado==null)return;
  if(JOptionPane.showConfirmDialog(tela,"Excluir o registro selecionado?","Confirmar exclusão",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
  T valor=selecionado;executar(()->{remover.accept(valor);return true;},ok->{JOptionPane.showMessageDialog(tela,"Registro excluído.");carregar();});
 }
 public <R> void executar(Supplier<R> tarefa,Consumer<R> sucesso){
  if(ocupado)return;ocupado=true;botoes();
  Map<java.awt.Component,Boolean> estados=new IdentityHashMap<>();bloquear(tela.getContentPane(),estados);
  new SwingWorker<R,Void>(){
   protected R doInBackground(){return tarefa.get();}
   protected void done(){ocupado=false;estados.forEach((c,v)->c.setEnabled(v));botoes();try{sucesso.accept(get());}catch(Exception e){erro(e.getCause()==null?e:e.getCause());}}
  }.execute();
 }
 private void bloquear(java.awt.Container p,Map<java.awt.Component,Boolean> estados){for(java.awt.Component c:p.getComponents()){estados.put(c,c.isEnabled());c.setEnabled(false);if(c instanceof java.awt.Container filho)bloquear(filho,estados);}}
 private void erro(Throwable e){JOptionPane.showMessageDialog(tela,e.getMessage(),"Não foi possível concluir",JOptionPane.ERROR_MESSAGE);}
}
