package model.dao;
import java.sql.*;
import model.bean.Clientes;
public class ClientesDAO extends CrudDAO<Clientes> {
 public ClientesDAO(){super("clientes","id_cliente");}
 protected Clientes mapear(ResultSet rs)throws SQLException { Clientes v=new Clientes();v.setIdCliente(rs.getInt("id_cliente"));v.setNome(rs.getString("nome"));v.setTelefone(rs.getString("telefone"));v.setEmail(rs.getString("email")); return v;}
 protected String inserirSql(){return "INSERT INTO clientes(nome,telefone,email) VALUES(?,?,?)";}
 protected String atualizarSql(){return "UPDATE clientes SET nome=?,telefone=?,email=? WHERE id_cliente=?";}
 protected void preencher(PreparedStatement ps,Clientes v,boolean atualizar)throws SQLException {ps.setString(1,v.getNome());ps.setString(2,v.getTelefone());ps.setString(3,v.getEmail()); if(atualizar)ps.setInt(4,v.getIdCliente());}
 protected int id(Clientes v){return v.getIdCliente();}
 protected void definirId(Clientes v,int id){v.setIdCliente(id);}
 protected void validar(Clientes v){v.setNome(model.Validacao.texto(v.getNome(),"o nome",true)); v.setTelefone(model.Validacao.texto(v.getTelefone(),"o telefone",false)); v.setEmail(model.Validacao.email(v.getEmail()));}
}
