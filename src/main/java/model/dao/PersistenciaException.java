package model.dao;
import java.sql.SQLException;
public class PersistenciaException extends RuntimeException {
 public PersistenciaException(String mensagem,Throwable causa){super(mensagem,causa);}
 public static PersistenciaException de(SQLException ex){
  String m=switch(ex.getErrorCode()){
   case 1451->"Este registro está vinculado a agendamentos. Remova os vínculos antes de excluir.";
   case 1452->"Cliente, tatuador ou estilo não encontrado. Atualize os cadastros.";
   case 1062->"Já existe um registro com esses dados.";
   default->"Não foi possível concluir a operação no banco: "+ex.getMessage();
  };return new PersistenciaException(m,ex);
 }
}
