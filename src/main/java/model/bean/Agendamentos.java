package model.bean;
import java.time.LocalDateTime;
import java.util.*;
public class Agendamentos {
 private int idAgendamento;
 private LocalDateTime dataHora;
 private String status="Agendado";
 private Clientes cliente;
 private Tatuadores tatuador;
 private List<EstilosArte> estilos=new ArrayList<>();
 public int getIdAgendamento(){return idAgendamento;}
 public void setIdAgendamento(int v){idAgendamento=v;}
 public LocalDateTime getDataHora(){return dataHora;}
 public void setDataHora(LocalDateTime v){dataHora=v;}
 public String getStatus(){return status;}
 public void setStatus(String v){status=v;}
 public Clientes getCliente(){return cliente;}
 public void setCliente(Clientes v){cliente=v;}
 public Tatuadores getTatuador(){return tatuador;}
 public void setTatuador(Tatuadores v){tatuador=v;}
 public List<EstilosArte> getEstilos(){return Collections.unmodifiableList(estilos);}
 public void setEstilos(List<EstilosArte> v){estilos=new ArrayList<>(v);}
}
