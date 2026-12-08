package model.bean;
public class EstilosArte {
 private int idEstilo;
 public int getIdEstilo(){return idEstilo;}
 public void setIdEstilo(int valor){this.idEstilo=valor;}
 private String nomeEstilo;
 public String getNomeEstilo(){return nomeEstilo;}
 public void setNomeEstilo(String valor){this.nomeEstilo=valor;}
 @Override public String toString(){return nomeEstilo;}
 @Override public boolean equals(Object o){return this==o || (o instanceof EstilosArte v && idEstilo>0 && idEstilo==v.idEstilo);}
 @Override public int hashCode(){return idEstilo>0?Integer.hashCode(idEstilo):System.identityHashCode(this);}
}

