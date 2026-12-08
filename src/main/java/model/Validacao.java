package model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.*;
public final class Validacao {
 private Validacao() {}
 public static String texto(String valor,String campo,boolean obrigatorio) {
  String t=valor==null?"":valor.trim();
  if(obrigatorio&&t.isEmpty()) throw new IllegalArgumentException("Informe "+campo+".");
  if(t.length()>45) throw new IllegalArgumentException(campo+" deve ter até 45 caracteres.");
  return t;
 }
 public static String email(String valor) {
  String t=texto(valor,"o e-mail",false);
  if(!t.isEmpty()&&!t.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Informe um e-mail válido.");
  return t;
 }
 public static BigDecimal comissao(String valor) {
  try {
   BigDecimal n=new BigDecimal(valor.trim().replace(',','.'));
   if(n.signum()<0||n.compareTo(new BigDecimal("100"))>0||n.stripTrailingZeros().scale()>2) throw new NumberFormatException();
   return n.setScale(2);
  }catch(RuntimeException e){throw new IllegalArgumentException("Comissão deve estar entre 0 e 100, com até duas casas decimais.");}
 }
 public static LocalDateTime data(String valor) {
  try{return LocalDateTime.parse(valor.trim(),DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT));}
  catch(RuntimeException e){throw new IllegalArgumentException("Informe uma data válida: dd/MM/aaaa HH:mm.");}
 }
 public static void id(int id){if(id<=0)throw new IllegalArgumentException("Selecione um registro válido.");}
}
