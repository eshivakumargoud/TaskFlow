package dev.portfolio;
import java.util.*;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.data.redis.core.StringRedisTemplate;import org.springframework.scheduling.annotation.Scheduled;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/jobs") public class Jobs {
 private final JdbcTemplate db;private final StringRedisTemplate redis;private final String worker=UUID.randomUUID().toString();
 public Jobs(JdbcTemplate db,StringRedisTemplate redis){this.db=db;this.redis=redis;}
 record Request(String kind,int value,int priority){}
 @PostMapping public Map<String,Object> submit(@RequestBody Request r){if(r.kind()==null||!Set.of("SUM","SQUARE").contains(r.kind())||r.value()<0||r.value()>1000000||r.priority()<0||r.priority()>10)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid job");String id=UUID.randomUUID().toString();db.update("insert into jobs(id,kind,value,priority) values(?,?,?,?)",id,r.kind(),r.value(),r.priority());return Map.of("id",id);}
 @GetMapping public List<Map<String,Object>> list(){return db.queryForList("select * from jobs order by created desc limit 100");}
 @Scheduled(fixedDelay=1000) public void work(){try{redis.opsForValue().set("worker:"+worker,"alive",java.time.Duration.ofSeconds(10));}catch(Exception ignored){}
 db.update("update jobs set status=case when attempts>=3 then 'FAILED' else 'QUEUED' end, owner=null where status='RUNNING' and lease_until<now()");
 var rows=db.queryForList("update jobs set status='RUNNING',attempts=attempts+1,owner=?,lease_until=now()+interval '30 seconds' where id=(select id from jobs where status='QUEUED' and available_at<=now() order by priority desc,created for update skip locked limit 1) returning *",worker);
 for(var row:rows){String id=(String)row.get("id");int attempts=((Number)row.get("attempts")).intValue();try{long result=JobLogic.execute((String)row.get("kind"),((Number)row.get("value")).intValue());db.update("update jobs set status='DONE',result=?,owner=null where id=? and owner=?",result,id,worker);}catch(Exception e){db.update("update jobs set status=?,available_at=now()+interval '5 seconds',owner=null where id=? and owner=?",JobLogic.failureState(attempts),id,worker);}}}
}
