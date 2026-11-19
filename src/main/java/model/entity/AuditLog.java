//package model.entity;
//
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "AuditLog")
//@Getter
//@Setter
//@NoArgsConstructor
//public class AuditLog {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    public Long id;
//
//    public LocalDateTime timestamp;
//    public String userEmail;
//    public String action;
//    public String httpMethod;
//    public String ipAddress;
//    public String details;
//}
