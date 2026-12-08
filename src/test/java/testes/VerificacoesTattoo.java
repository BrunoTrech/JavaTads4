package testes;
import model.Validacao;
import model.bean.*;
import model.dao.*;
import java.math.BigDecimal;
import java.sql.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;
public class VerificacoesTattoo {
 private static int total;
 private static void ok(boolean v,String nome){total++;if(!v)throw new AssertionError(nome);}
 private static void invalido(Runnable r,String nome){try{r.run();throw new AssertionError(nome);}catch(IllegalArgumentException e){total++;}}
 public static void main(String[] args)throws Exception{
  ok(Validacao.texto("  Ana  ","nome",true).equals("Ana"),"trim");
  invalido(()->Validacao.texto(" ","nome",true),"nome vazio");
  invalido(()->Validacao.texto("x".repeat(46),"nome",true),"limite do banco");
  ok(Validacao.email("").isEmpty(),"email opcional");
  ok(Validacao.email("ana@example.com").equals("ana@example.com"),"email valido");
  invalido(()->Validacao.email("ana@@site"),"email invalido");
  ok(Validacao.comissao("12,50").equals(new BigDecimal("12.50")),"decimal brasileiro");
  ok(Validacao.comissao("0").equals(new BigDecimal("0.00")),"zero");
  ok(Validacao.comissao("100").equals(new BigDecimal("100.00")),"cem");
  for(String valor:List.of("-1","100.01","1.234","abc",""))invalido(()->Validacao.comissao(valor),"comissao "+valor);
  ok(Validacao.data("29/02/2028 10:30").getDayOfMonth()==29,"bissexto");
  invalido(()->Validacao.data("29/02/2027 10:30"),"data impossivel");
  invalido(()->Validacao.data("31/04/2027 10:30"),"abril");
  invalido(()->Validacao.data("01/01/2027 24:00"),"hora");
  Clientes c1=new Clientes(),c2=new Clientes();ok(!c1.equals(c2),"novos clientes distintos");c1.setIdCliente(4);c2.setIdCliente(4);ok(c1.equals(c2)&&c1.hashCode()==c2.hashCode(),"selecao combo por id");
  Agendamentos a=agendamento();AgendamentosDAO.validar(a);total++;
  a.setStatus("Outro");invalido(()->AgendamentosDAO.validar(a),"status");a.setStatus("Agendado");a.setCliente(null);invalido(()->AgendamentosDAO.validar(a),"cliente obrigatorio");
  testarTransacao(false);testarTransacao(true);
  System.out.println("OK: "+total+" verificações. Transações testadas com JDBC simulado; sem acesso ao MySQL real.");
 }
 private static Agendamentos agendamento(){Agendamentos a=new Agendamentos();Clientes c=new Clientes();c.setIdCliente(1);Tatuadores t=new Tatuadores();t.setIdTatuador(2);EstilosArte e=new EstilosArte();e.setIdEstilo(3);a.setCliente(c);a.setTatuador(t);a.setDataHora(Validacao.data("01/06/2027 10:00"));a.setEstilos(List.of(e));return a;}
 private static void testarTransacao(boolean falhar)throws Exception{
  BancoFake banco=new BancoFake(falhar);DriverManager.registerDriver(banco);
  Path config=Files.createTempFile("tattoo-teste-", ".properties");Files.writeString(config,"url=jdbc:tattoo-fake:teste\nusuario=teste\nsenha=teste\n");
  String anterior=System.getProperty("tattoo.config");System.setProperty("tattoo.config",config.toString());
  try{
   Agendamentos a=agendamento();
   try{new AgendamentosDAO().create(a);if(falhar)throw new AssertionError("Falha SQL deveria propagar");}
   catch(PersistenciaException e){if(!falhar)throw e;}
   ok(banco.commit==(!falhar?1:0),"commit somente no sucesso");ok(banco.rollback==(falhar?1:0),"rollback no erro");ok(a.getIdAgendamento()==(falhar?0:77),"id somente apos commit");ok(banco.fechada,"fechar conexao");
  }finally{if(anterior==null)System.clearProperty("tattoo.config");else System.setProperty("tattoo.config",anterior);DriverManager.deregisterDriver(banco);Files.deleteIfExists(config);}
 }
 private static Object padrao(Class<?> t){if(t==boolean.class)return false;if(t==int.class)return 0;if(t==long.class)return 0L;return null;}
 @SuppressWarnings("unchecked") private static <T>T proxy(Class<T> tipo,InvocationHandler h){return (T)Proxy.newProxyInstance(VerificacoesTattoo.class.getClassLoader(),new Class<?>[]{tipo},h);}
 private static class BancoFake implements Driver{
  final boolean falhar;int commit,rollback;boolean fechada;
  BancoFake(boolean falhar){this.falhar=falhar;}
  public boolean acceptsURL(String u){return u.startsWith("jdbc:tattoo-fake:");}
  public Connection connect(String u,Properties p){if(!acceptsURL(u))return null;return proxy(Connection.class,(o,m,a)->switch(m.getName()){
   case "prepareStatement"->statement((String)a[0]);case "commit"->{commit++;yield null;}case "rollback"->{rollback++;yield null;}case "close"->{fechada=true;yield null;}default->padrao(m.getReturnType());});}
  PreparedStatement statement(String sql){return proxy(PreparedStatement.class,(o,m,a)->switch(m.getName()){
   case "executeQuery"->resultado(sql.startsWith("SELECT id_tatuador"));case "getGeneratedKeys"->resultado(true);case "executeUpdate"->1;
   case "executeBatch"->{if(falhar)throw new SQLException("Falha simulada ao vincular estilo");yield new int[]{1};}
   default->padrao(m.getReturnType());});}
  ResultSet resultado(boolean temLinha){int[] n={0};return proxy(ResultSet.class,(o,m,a)->switch(m.getName()){case "next"->temLinha&&n[0]++==0;case "getInt"->77;default->padrao(m.getReturnType());});}
  public DriverPropertyInfo[] getPropertyInfo(String u,Properties p){return new DriverPropertyInfo[0];}public int getMajorVersion(){return 1;}public int getMinorVersion(){return 0;}public boolean jdbcCompliant(){return false;}public Logger getParentLogger(){return Logger.getGlobal();}
 }
}

