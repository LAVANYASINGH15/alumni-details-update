package edu.iiitb.alumni.model;

import jakarta.persistence.*;

/** One educational qualification of an alumnus. */
@Entity
@Table(name = "alumni_education")
public class AlumniEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alumni_id", nullable = false)
    private Alumni alumni;

    @Column(name = "degree", nullable = false, length = 100)
    private String degree;

    @Column(name = "passing_year", nullable = false)
    private Integer passingYear;

    @Column(name = "joining_year", nullable = false)
    private Integer joiningYear;

    @Column(name = "college_name", nullable = false, length = 150)
    private String collegeName;

    @Column(name = "address", length = 255)
    private String address;

    public AlumniEducation() {
    }

    public Long getId() { return id; }
    public Alumni getAlumni() { return alumni; }
    public void setAlumni(Alumni alumni) { this.alumni = alumni; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public Integer getPassingYear() { return passingYear; }
    public void setPassingYear(Integer passingYear) { this.passingYear = passingYear; }
    public Integer getJoiningYear() { return joiningYear; }
    public void setJoiningYear(Integer joiningYear) { this.joiningYear = joiningYear; }
    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
