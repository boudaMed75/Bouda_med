package bouda.med.company.token;

import java.util.Date;

import bouda.med.company.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity

public class Token {
    @Id
    @GeneratedValue
    public Integer id;
  
    @Column(unique = true)
    private String token;
  
  
    @Enumerated(EnumType.STRING)
    public TokenType tokenType = TokenType.BEARER;
  
    public boolean revoked;
  
    public boolean expired;
  
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    public User user;


    private Date expirationDate;
}
