package ian.insta_clone.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User extends Auditable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 30)
  private String username;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Column(name = "display_name", length = 50)
  private String displayName;

  @Column(length = 300)
  private String bio;

  @Column(name = "profile_pic_url", length = 2048)
  private String profilePicUrl;

  @Column(name = "follower_count", nullable = false)
  private int followerCount = 0;

  @Column(name = "following_count", nullable = false)
  private int followingCount = 0;

  @Column(name = "post_count", nullable = false)
  private int postCount = 0;
}
