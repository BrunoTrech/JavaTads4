package model.bean;
public class Tatuadores {
 private int idTatuador;
 public int getIdTatuador(){return idTatuador;}
 public void setIdTatuador(int valor){this.idTatuador=valor;}
 private String nome;
 public String getNome(){return nome;}
 public void setNome(String valor){this.nome=valor;}
 private String especialidade;
 public String getEspecialidade(){return especialidade;}
 public void setEspecialidade(String valor){this.especialidade=valor;}
 private java.math.BigDecimal comissao;
 public java.math.BigDecimal getComissao(){return comissao;}
 public void setComissao(java.math.BigDecimal valor){this.comissao=valor;}
 @Override public String toString(){return nome;}
 @Override public boolean equals(Object o){return this==o || (o instanceof Tatuadores v && idTatuador>0 && idTatuador==v.idTatuador);}
 @Override public int hashCode(){return idTatuador>0?Integer.hashCode(idTatuador):System.identityHashCode(this);}
}

