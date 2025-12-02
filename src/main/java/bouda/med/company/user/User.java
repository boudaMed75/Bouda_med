package bouda.med.company.user;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.Modules;
import bouda.med.company.models.PhotoProfil;
import bouda.med.company.models.Projet;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import bouda.med.company.token.Token;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.CascadeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity(name = "encadrants")
@EntityListeners(EncryptionEntityListener.class)
@EqualsAndHashCode(callSuper = true, exclude = {"projets", "modules", "tokens", "participations"})
@ToString(exclude = {"projets", "modules", "tokens", "participations"})
public class User extends AuditableEntity implements UserDetails{

    @Id
    private String id;

    @EncryptedField
    private String nom ;
    
    @EncryptedField
    private String prenom ;

    
    @Column(unique = true)
    // @EncryptedField  // Removed encryption for email field
    private String email ;

    @Column(unique = true)
    @EncryptedField
    private String code;

    @JsonProperty("pass_word") 
    private String passWord ;

    // OAuth2 fields for Google integration
    @EncryptedField
    private String googleId; // Google's unique user identifier
    
    @EncryptedField
    private String provider; // "google", "local", etc.
    
    @EncryptedField
    private String profilePicture; // Google profile picture URL
    
    @EncryptedField
    private Boolean emailVerified; // Whether email is verified by Google
    
    @EncryptedField
    private Boolean is_active;

    @EncryptedField
    private String profil_img;

    @Enumerated(EnumType.STRING)
    private Role role;

    @JsonIgnore
    @OneToMany(mappedBy = "chef" , fetch = FetchType.LAZY)
    private List<Projet> projets;

    @OneToMany(mappedBy = "encadrant" , fetch =  FetchType.LAZY)
    @JsonIgnore
    private List<Modules> modules;

    @OneToMany(mappedBy = "user" , fetch =  FetchType.LAZY)
    @JsonIgnore
    private List<Token> tokens;

    // Participations aux réunions - Many-to-Many relationship with Renion through Participant
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private List<bouda.med.company.models.Participant> participations;


    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
      return role.getAuthorities();
    }
    
    @Override
    public String getPassword() {
        return passWord;
    }
    
    @Override
    public String getUsername() {
        return email;
    }
    
    @Override
    public boolean isAccountNonExpired() {
      return true;
    }
  
    @Override
    public boolean isAccountNonLocked() {
      return true;
    }
  
    @Override
    public boolean isCredentialsNonExpired() {
      return true;
    }
  
    @Override
    public boolean isEnabled() {
      return true;
    }
    
   
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) &&
                Objects.equals(nom, user.nom) &&
                Objects.equals(prenom, user.prenom) &&
                Objects.equals(email, user.email) &&
                Objects.equals(code, user.code) &&
                Objects.equals(googleId, user.googleId) &&
                Objects.equals(provider, user.provider) &&
                Objects.equals(profilePicture, user.profilePicture) &&
                Objects.equals(emailVerified, user.emailVerified) &&
                Objects.equals(is_active, user.is_active) &&
                Objects.equals(profil_img, user.profil_img) &&
                role == user.role;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, nom, prenom, email, code, googleId, provider, 
                profilePicture, emailVerified, is_active, profil_img, role);
    }
    
    // Add custom builder method for is_active field
    public static class UserBuilder {
        public UserBuilder active(boolean isActive) {
            this.is_active = isActive;
            return this;
        }
    }
}