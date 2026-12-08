package conexao;
import java.sql.*;
import java.util.*;
import model.dao.PersistenciaException;
/** Verifica o esquema com consultas sem alterar dados. */
public final class DiagnosticoBanco {
 private DiagnosticoBanco(){}
 public static String verificar(){
  Map<String,String> consultas=new LinkedHashMap<>();
  consultas.put("clientes","SELECT id_cliente,nome,telefone,email FROM clientes WHERE 1=0");
  consultas.put("tatuadores","SELECT id_tatuador,nome,especialidade,comissao FROM tatuadores WHERE 1=0");
  consultas.put("estilos_arte","SELECT id_estilo,nome_estilo FROM estilos_arte WHERE 1=0");
  consultas.put("agendamentos","SELECT id_agendamento,data_hora,status,tatuadores_id_tatuador,clientes_id_cliente FROM agendamentos WHERE 1=0");
  consultas.put("associação de estilos","SELECT agendamentos_id_agendamento,estilos_arte_id_estilo FROM agendamentos_has_estilos_arte WHERE 1=0");
  try(Connection c=Conexao.getConexao()){
   c.setReadOnly(true);StringBuilder resultado=new StringBuilder("Conexão OK — banco: "+c.getCatalog()+"\n");
   for(var entrada:consultas.entrySet())try(PreparedStatement p=c.prepareStatement(entrada.getValue());ResultSet r=p.executeQuery()){resultado.append(entrada.getKey()).append(": colunas OK\n");}
   return resultado.append("Nenhum dado foi alterado.").toString();
  }catch(SQLException e){throw PersistenciaException.de(e);}
 }
 public static void main(String[] args){System.out.println(verificar());}
}
