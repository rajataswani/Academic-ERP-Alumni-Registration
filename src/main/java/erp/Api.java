package erp;
import java.util.*;
import java.time.Year;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.web.csrf.CsrfToken;
@RestController @RequestMapping("/api") public class Api {
 final JdbcTemplate db; Api(JdbcTemplate db){this.db=db;}
 record Education(String qualification,String institution,Integer year){}
 record Employment(Long organisationId,String position,Integer startYear,Integer endYear){}
 record Registration(Long studentId,String email,String phone,List<Education> education,List<Employment> employment){}
 record Student(Long id,String rollNumber,String name,Integer year,String degree,String email){}
 static void require(boolean ok,String msg){if(!ok)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,msg);}
 static boolean valid(String s,int max){return s!=null&&!s.isBlank()&&s.length()<=max;}
 static boolean email(String s){return valid(s,254)&&s.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");}
 static boolean year(Integer y){return y!=null&&y>=1900&&y<=Year.now().getValue();}
 @GetMapping("/me") Map<String,Object> me(@AuthenticationPrincipal OidcUser u,CsrfToken token){return Map.of("email",u.getEmail(),"admin",u.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")),"csrf",token.getToken());}
 @GetMapping("/students") List<Map<String,Object>> search(@RequestParam String name,@RequestParam int year,@AuthenticationPrincipal OidcUser u){require(valid(name,120)&&year(year),"Enter valid name and year");return db.queryForList("SELECT id AS \"id\",name AS \"name\",roll_number AS \"rollNumber\",degree AS \"degree\",graduation_year AS \"year\" FROM students WHERE graduation_year=? AND LOWER(name) LIKE ? AND LOWER(verified_email)=LOWER(?)",year,"%"+name.trim().toLowerCase(Locale.ROOT)+"%",u.getEmail());}
 @GetMapping("/organisations") List<Map<String,Object>> organisations(){return db.queryForList("SELECT id AS \"id\",name AS \"name\" FROM organisations ORDER BY name");}
 @PostMapping("/register") @Transactional public Map<String,Object> register(@RequestBody Registration r,@AuthenticationPrincipal OidcUser u){
 require(r.studentId()!=null&&email(r.email())&&r.phone()!=null&&r.phone().matches("\\+?[0-9]{7,15}"),"Valid student, email and phone required");
 require(r.education()!=null&&r.employment()!=null&&r.education().size()<=30&&r.employment().size()<=30,"Invalid history");
 var student=db.queryForList("SELECT id FROM students WHERE id=? AND LOWER(verified_email)=LOWER(?)",r.studentId(),u.getEmail()); if(student.isEmpty())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Academic record does not belong to you");
 if(db.queryForObject("SELECT COUNT(*) FROM alumni WHERE student_id=? OR google_subject=?",Integer.class,r.studentId(),u.getSubject())>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Already registered");
 for(var e:r.education()) require(e!=null&&valid(e.qualification(),120)&&valid(e.institution(),160)&&year(e.year()),"Invalid education entry");
 for(var e:r.employment()){require(e!=null&&e.organisationId()!=null&&valid(e.position(),120)&&year(e.startYear())&&(e.endYear()==null||(year(e.endYear())&&e.endYear()>=e.startYear())),"Invalid employment entry");require(db.queryForObject("SELECT COUNT(*) FROM organisations WHERE id=?",Integer.class,e.organisationId())==1,"Unknown organisation");}
 var keys=new GeneratedKeyHolder(); db.update(c->{var p=c.prepareStatement("INSERT INTO alumni(student_id,google_subject,contact_email,phone) VALUES(?,?,?,?)",new String[]{"id"});p.setLong(1,r.studentId());p.setString(2,u.getSubject());p.setString(3,r.email());p.setString(4,r.phone());return p;},keys); long id=Objects.requireNonNull(keys.getKey()).longValue();
 for(var e:r.education())db.update("INSERT INTO education(alumni_id,qualification,institution,completion_year) VALUES(?,?,?,?)",id,e.qualification(),e.institution(),e.year());
 for(var e:r.employment())db.update("INSERT INTO employment(alumni_id,organisation_id,position,start_year,end_year) VALUES(?,?,?,?,?)",id,e.organisationId(),e.position(),e.startYear(),e.endYear());return Map.of("message","Registration successful","id",id);}
 @GetMapping("/admin/alumni") List<Map<String,Object>> alumni(){return db.queryForList("SELECT a.id AS \"id\",s.name AS \"name\",s.roll_number AS \"rollNumber\",a.contact_email AS \"email\",a.phone AS \"phone\" FROM alumni a JOIN students s ON s.id=a.student_id ORDER BY a.id");}
 @PostMapping("/admin/students") Map<String,String> add(@RequestBody Student s){require(s.id()!=null&&s.id()>0&&valid(s.rollNumber(),30)&&valid(s.name(),120)&&year(s.year())&&valid(s.degree(),120)&&email(s.email()),"Invalid student fields");db.update("INSERT INTO students(id,roll_number,name,graduation_year,degree,verified_email) VALUES(?,?,?,?,?,?)",s.id(),s.rollNumber(),s.name(),s.year(),s.degree(),s.email());return Map.of("message","Academic record created");}
}
