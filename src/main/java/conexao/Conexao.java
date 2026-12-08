package conexao;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Properties;
import model.dao.PersistenciaException;
public final class Conexao {
 private Conexao(){}
 public static Connection getConexao(){
  Properties p=new Properties();Path arquivo=Path.of(System.getProperty("tattoo.config","db.properties"));
  if(Files.exists(arquivo))try(InputStream in=Files.newInputStream(arquivo)){p.load(in);}catch(IOException e){throw new PersistenciaException("Não foi possível ler db.properties.",e);}
  String url=config(p,"url","TATTOO_DB_URL","jdbc:mysql://localhost:3306/Tatuagem?connectTimeout=5000&socketTimeout=10000");
  try{return DriverManager.getConnection(url,config(p,"usuario","TATTOO_DB_USER","root"),config(p,"senha","TATTOO_DB_PASSWORD","root"));}
  catch(SQLException e){throw new PersistenciaException("Falha na conexão com o MySQL. Confira serviço, porta, banco Tatuagem e credenciais em db.properties.",e);}
 }
 private static String config(Properties p,String chave,String env,String padrao){String v=System.getenv(env);return v!=null?v:p.getProperty(chave,padrao);}
 public static void fecharConexao(Connection c){fechar(c);}
 public static void fecharConexao(Connection c,PreparedStatement s){fechar(s);fechar(c);}
 public static void fecharConexao(Connection c,PreparedStatement s,ResultSet r){fechar(r);fechar(s);fechar(c);}
 private static void fechar(AutoCloseable r){if(r!=null)try{r.close();}catch(Exception e){java.util.logging.Logger.getLogger(Conexao.class.getName()).log(java.util.logging.Level.WARNING,"Falha ao fechar JDBC",e);}}
}
