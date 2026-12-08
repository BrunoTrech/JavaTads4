package model.dao;
import conexao.Conexao;
import java.sql.*;
import java.util.ArrayList;
/** Base JDBC dos cadastros. Os nomes SQL vêm somente das subclasses. */
public abstract class CrudDAO<T> {
 private final String tabela,chave;
 protected CrudDAO(String tabela,String chave){this.tabela=tabela;this.chave=chave;}
 protected abstract T mapear(ResultSet rs)throws SQLException;
 protected abstract String inserirSql();
 protected abstract String atualizarSql();
 protected abstract void preencher(PreparedStatement ps,T valor,boolean atualizar)throws SQLException;
 protected abstract int id(T valor);
 protected abstract void definirId(T valor,int id);
 protected abstract void validar(T valor);
 public ArrayList<T> read(){
  try(Connection c=Conexao.getConexao();PreparedStatement ps=c.prepareStatement("SELECT * FROM "+tabela+" ORDER BY "+chave);ResultSet rs=ps.executeQuery()){
   ArrayList<T> lista=new ArrayList<>();while(rs.next())lista.add(mapear(rs));return lista;
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public T read(int id){
  model.Validacao.id(id);
  try(Connection c=Conexao.getConexao();PreparedStatement ps=c.prepareStatement("SELECT * FROM "+tabela+" WHERE "+chave+"=?")){
   ps.setInt(1,id);try(ResultSet rs=ps.executeQuery()){return rs.next()?mapear(rs):null;}
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public void create(T valor){
  validar(valor);
  try(Connection c=Conexao.getConexao();PreparedStatement ps=c.prepareStatement(inserirSql(),Statement.RETURN_GENERATED_KEYS)){
   preencher(ps,valor,false);ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())definirId(valor,rs.getInt(1));}
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public void update(T valor){
  validar(valor);model.Validacao.id(id(valor));
  try(Connection c=Conexao.getConexao();PreparedStatement ps=c.prepareStatement(atualizarSql())){
   preencher(ps,valor,true);if(ps.executeUpdate()==0)throw new IllegalStateException("Registro não encontrado. Atualize a lista.");
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public void destroy(T valor){
  model.Validacao.id(id(valor));
  try(Connection c=Conexao.getConexao();PreparedStatement ps=c.prepareStatement("DELETE FROM "+tabela+" WHERE "+chave+"=?")){
   ps.setInt(1,id(valor));if(ps.executeUpdate()==0)throw new IllegalStateException("Registro não encontrado. Atualize a lista.");
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
}
