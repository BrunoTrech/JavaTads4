package model.dao;
import java.sql.*;
import model.bean.EstilosArte;
public class EstilosArteDAO extends CrudDAO<EstilosArte> {
 public EstilosArteDAO(){super("estilos_arte","id_estilo");}
 protected EstilosArte mapear(ResultSet rs)throws SQLException { EstilosArte v=new EstilosArte();v.setIdEstilo(rs.getInt("id_estilo"));v.setNomeEstilo(rs.getString("nome_estilo")); return v;}
 protected String inserirSql(){return "INSERT INTO estilos_arte(nome_estilo) VALUES(?)";}
 protected String atualizarSql(){return "UPDATE estilos_arte SET nome_estilo=? WHERE id_estilo=?";}
 protected void preencher(PreparedStatement ps,EstilosArte v,boolean atualizar)throws SQLException {ps.setString(1,v.getNomeEstilo()); if(atualizar)ps.setInt(2,v.getIdEstilo());}
 protected int id(EstilosArte v){return v.getIdEstilo();}
 protected void definirId(EstilosArte v,int id){v.setIdEstilo(id);}
 protected void validar(EstilosArte v){v.setNomeEstilo(model.Validacao.texto(v.getNomeEstilo(),"o nome do estilo",true));}
}
