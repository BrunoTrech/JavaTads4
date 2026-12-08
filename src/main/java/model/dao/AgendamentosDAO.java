package model.dao;
import conexao.Conexao;
import java.sql.*;
import java.util.*;
import model.Validacao;
import model.bean.*;
public class AgendamentosDAO {
 public static final List<String> STATUS=List.of("Agendado","Confirmado","Concluído","Cancelado");
 public static void validar(Agendamentos a){
  if(a.getDataHora()==null)throw new IllegalArgumentException("Informe a data e hora.");
  if(a.getDataHora().getYear()<1000||a.getDataHora().getYear()>9999)throw new IllegalArgumentException("Ano fora do intervalo do MySQL.");
  if(a.getCliente()==null||a.getTatuador()==null)throw new IllegalArgumentException("Selecione cliente e tatuador.");
  Validacao.id(a.getCliente().getIdCliente());Validacao.id(a.getTatuador().getIdTatuador());
  if(!STATUS.contains(a.getStatus()))throw new IllegalArgumentException("Selecione um status válido.");
  for(EstilosArte e:a.getEstilos()){if(e==null)throw new IllegalArgumentException("Estilo inválido.");Validacao.id(e.getIdEstilo());}
 }
 public ArrayList<Agendamentos> read(){return consultar(null);}
 public Agendamentos read(int id){Validacao.id(id);var lista=consultar(id);return lista.isEmpty()?null:lista.get(0);}
 private ArrayList<Agendamentos> consultar(Integer id){
  String sql="SELECT a.*,c.nome cliente_nome,c.telefone,c.email,t.nome tatuador_nome,t.especialidade,t.comissao,e.id_estilo,e.nome_estilo FROM agendamentos a JOIN clientes c ON c.id_cliente=a.clientes_id_cliente JOIN tatuadores t ON t.id_tatuador=a.tatuadores_id_tatuador LEFT JOIN agendamentos_has_estilos_arte ae ON ae.agendamentos_id_agendamento=a.id_agendamento LEFT JOIN estilos_arte e ON e.id_estilo=ae.estilos_arte_id_estilo"+(id==null?"":" WHERE a.id_agendamento=?")+" ORDER BY a.data_hora,a.id_agendamento,e.nome_estilo";
  try(Connection c=Conexao.getConexao();PreparedStatement ps=c.prepareStatement(sql)){
   if(id!=null)ps.setInt(1,id);
   try(ResultSet rs=ps.executeQuery()){
    Map<Integer,Agendamentos> lista=new LinkedHashMap<>();
    while(rs.next()){
     int chave=rs.getInt("id_agendamento");Agendamentos a=lista.get(chave);
     if(a==null){
      a=new Agendamentos();a.setIdAgendamento(chave);a.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());a.setStatus(rs.getString("status"));
      Clientes cliente=new Clientes();cliente.setIdCliente(rs.getInt("clientes_id_cliente"));cliente.setNome(rs.getString("cliente_nome"));cliente.setTelefone(rs.getString("telefone"));cliente.setEmail(rs.getString("email"));a.setCliente(cliente);
      Tatuadores tatuador=new Tatuadores();tatuador.setIdTatuador(rs.getInt("tatuadores_id_tatuador"));tatuador.setNome(rs.getString("tatuador_nome"));tatuador.setEspecialidade(rs.getString("especialidade"));tatuador.setComissao(rs.getBigDecimal("comissao"));a.setTatuador(tatuador);lista.put(chave,a);
     }
     int estiloId=rs.getInt("id_estilo");if(!rs.wasNull()){EstilosArte e=new EstilosArte();e.setIdEstilo(estiloId);e.setNomeEstilo(rs.getString("nome_estilo"));var estilos=new ArrayList<>(a.getEstilos());estilos.add(e);a.setEstilos(estilos);}
    }return new ArrayList<>(lista.values());
   }
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public void create(Agendamentos a){salvar(a,false);}
 public void update(Agendamentos a){salvar(a,true);}
 private void salvar(Agendamentos a,boolean atualizar){
  validar(a);if(atualizar)Validacao.id(a.getIdAgendamento());
  try(Connection c=Conexao.getConexao()){
   c.setAutoCommit(false);
   try{
    // Serializa reservas do mesmo tatuador. O esquema original não possui duração.
    try(PreparedStatement p=c.prepareStatement("SELECT id_tatuador FROM tatuadores WHERE id_tatuador=? FOR UPDATE")){
     p.setInt(1,a.getTatuador().getIdTatuador());try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Tatuador não encontrado.");}
    }
    if(atualizar)exigirRegistro(c,a.getIdAgendamento());
    if(!"Cancelado".equals(a.getStatus())){
     try(PreparedStatement p=c.prepareStatement("SELECT id_agendamento FROM agendamentos WHERE tatuadores_id_tatuador=? AND data_hora=? AND (status IS NULL OR status <> 'Cancelado') AND id_agendamento<>? FOR UPDATE")){
      p.setInt(1,a.getTatuador().getIdTatuador());p.setTimestamp(2,Timestamp.valueOf(a.getDataHora()));p.setInt(3,atualizar?a.getIdAgendamento():0);
      try(ResultSet r=p.executeQuery()){if(r.next())throw new IllegalArgumentException("Este tatuador já possui agendamento nesse horário.");}
     }
    }
    String sql=atualizar?"UPDATE agendamentos SET data_hora=?,status=?,tatuadores_id_tatuador=?,clientes_id_cliente=? WHERE id_agendamento=?":"INSERT INTO agendamentos(data_hora,status,tatuadores_id_tatuador,clientes_id_cliente) VALUES(?,?,?,?)";
    int id=a.getIdAgendamento();
    try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
     p.setTimestamp(1,Timestamp.valueOf(a.getDataHora()));p.setString(2,a.getStatus());p.setInt(3,a.getTatuador().getIdTatuador());p.setInt(4,a.getCliente().getIdCliente());if(atualizar)p.setInt(5,id);p.executeUpdate();
     if(!atualizar)try(ResultSet r=p.getGeneratedKeys()){if(!r.next())throw new SQLException("ID não retornado.");id=r.getInt(1);}
    }
    removerEstilos(c,id);
    try(PreparedStatement p=c.prepareStatement("INSERT INTO agendamentos_has_estilos_arte(agendamentos_id_agendamento,estilos_arte_id_estilo) VALUES(?,?)")){
     for(EstilosArte e:new LinkedHashSet<>(a.getEstilos())){p.setInt(1,id);p.setInt(2,e.getIdEstilo());p.addBatch();}p.executeBatch();
    }
    c.commit();a.setIdAgendamento(id);
   }catch(SQLException|RuntimeException e){try{c.rollback();}catch(SQLException erro){e.addSuppressed(erro);}throw e;}
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public void destroy(Agendamentos a){
  Validacao.id(a.getIdAgendamento());
  try(Connection c=Conexao.getConexao()){
   c.setAutoCommit(false);try{
    exigirRegistro(c,a.getIdAgendamento());removerEstilos(c,a.getIdAgendamento());
    try(PreparedStatement p=c.prepareStatement("DELETE FROM agendamentos WHERE id_agendamento=?")){p.setInt(1,a.getIdAgendamento());p.executeUpdate();}c.commit();
   }catch(SQLException|RuntimeException e){try{c.rollback();}catch(SQLException erro){e.addSuppressed(erro);}throw e;}
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 private void exigirRegistro(Connection c,int id)throws SQLException{
  try(PreparedStatement p=c.prepareStatement("SELECT id_agendamento FROM agendamentos WHERE id_agendamento=? FOR UPDATE")){
   p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalStateException("Agendamento não encontrado. Atualize a lista.");}
  }
 }
 private void removerEstilos(Connection c,int id)throws SQLException{
  try(PreparedStatement p=c.prepareStatement("DELETE FROM agendamentos_has_estilos_arte WHERE agendamentos_id_agendamento=?")){p.setInt(1,id);p.executeUpdate();}
 }
}
