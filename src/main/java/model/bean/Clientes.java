package model.bean;
public class Clientes {
 private int idCliente;
 public int getIdCliente(){return idCliente;}
 public void setIdCliente(int valor){this.idCliente=valor;}
 private String nome;
 public String getNome(){return nome;}
 public void setNome(String valor){this.nome=valor;}
 private String telefone;
 public String getTelefone(){return telefone;}
 public void setTelefone(String valor){this.telefone=valor;}
 private String email;
 public String getEmail(){return email;}
 public void setEmail(String valor){this.email=valor;}
 @Override public String toString(){return nome;}
 @Override public boolean equals(Object o){return this==o || (o instanceof Clientes v && idCliente>0 && idCliente==v.idCliente);}
 @Override public int hashCode(){return idCliente>0?Integer.hashCode(idCliente):System.identityHashCode(this);}
}

