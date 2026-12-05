package se.jobboost.favorite;

import jakarta.persistence.*;

@Entity
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

  @Column(nullable = false, unique = true)
  private String jobId;

  private String title;
  private String company;
  private String url;

  @Enumerated(EnumType.STRING)
  private FavoriteStatus status = FavoriteStatus.SAVED;

  private String notes;

    protected Favorite() {
  }

    protected Favorite(String jobId, String title, String company, String url) {

    this.jobId = jobId;
    this.title = title;
    this.company = company;
    this.url = url;
    }

    public Long getId(){
    return id;
    }

    public String getJobId() {
    return jobId;

    }

    public String getTitle() {
    return title;
    }

    public String getCompany() {
    return company;
    }

    public String getUrl() {
    return url;
    }

    public FavoriteStatus getStatus(){
    return status;
    }

    public String getNotes() {
    return notes;
    }

    public void setStatus(FavoriteStatus status) {
    this.status = status;

    }
    public void setNotes(String notes) {
    this.notes = notes;

    

}
}