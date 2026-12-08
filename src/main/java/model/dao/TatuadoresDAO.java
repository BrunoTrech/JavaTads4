package model.dao;
import java.sql.*;
import model.bean.Tatuadores;
public class TatuadoresDAO extends CrudDAO<Tatuadores> {
 public TatuadoresDAO(){super("tatuadores","id_tatuador");}
 protected Tatuadores mapear(ResultSet rs)throws SQLException { Tatuadores v=new Tatuadores();v.setIdTatuador(rs.getInt("id_tatuador"));v.setNome(rs.getString("nome"));v.setEspecialidade(rs.getString("especialidade"));v.setComissao(rs.getBigDecimal("comissao")); return v;}
 protected String inserirSql(){return "INSERT INTO tatuadores(nome,especialidade,comissao) VALUES(?,?,?)";}
 protected String atualizarSql(){return "UPDATE tatuadores SET nome=?,especialidade=?,comissao=? WHERE id_tatuador=?";}
 protected void preencher(PreparedStatement ps,Tatuadores v,boolean atualizar)throws SQLException {ps.setString(1,v.getNome());ps.setString(2,v.getEspecialidade());ps.setBigDecimal(3,v.getComissao()); if(atualizar)ps.setInt(4,v.getIdTatuador());}
 protected int id(Tatuadores v){return v.getIdTatuador();}
 protected void definirId(Tatuadores v,int id){v.setIdTatuador(id);}
 protected void validar(Tatuadores v){v.setNome(model.Validacao.texto(v.getNome(),"o nome",true)); v.setEspecialidade(model.Validacao.texto(v.getEspecialidade(),"a especialidade",false)); v.setComissao(model.Validacao.comissao(v.getComissao()==null?"0":v.getComissao().toPlainString()));}
}
