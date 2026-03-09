package com.ytt.sports.config;

import com.ytt.sports.entity.User;
import com.ytt.sports.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Configuration
public class DataInitializer {

  @Bean
  public CommandLineRunner initData(JdbcTemplate jdbcTemplate, UserService userService,
      PasswordEncoder passwordEncoder) {
    return args -> {
      try {
        // ... (existing scripts)
        ClassPathResource resource = new ClassPathResource("data.sql");
        runScript(jdbcTemplate, resource);

        ClassPathResource resourceDesc = new ClassPathResource("data_desc.sql");
        runScript(jdbcTemplate, resourceDesc);

        ClassPathResource resourceVenue = new ClassPathResource("data_venue_init.sql");
        runScript(jdbcTemplate, resourceVenue);

        ClassPathResource resourceCoach = new ClassPathResource("data_coach_init.sql");
        runScript(jdbcTemplate, resourceCoach);

        // Check and init Venues via Java to be safe
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM venue", Integer.class) < 5) {
          System.out.println("Venues missing, inserting default venues...");
          jdbcTemplate.execute(
              "INSERT INTO venue (name, address, description, open_time, close_time, price_per_hour, status, created_at) VALUES "
                  +
                  "('奥体中心羽毛球馆', '奥林匹克公园南路1号', '专业比赛级场地，木地板+塑胶地胶', '09:00:00', '22:00:00', 60.00, 1, NOW())," +
                  "('朝阳公园篮球中心', '朝阳公园南路1号', '室内木地板，中央空调', '08:00:00', '22:00:00', 200.00, 1, NOW())," +
                  "('国家网球中心', '林萃路2号', '法网同款红土场地', '08:00:00', '20:00:00', 150.00, 1, NOW())," +
                  "('工人体育场游泳馆', '工人体育场北路', '50米标准泳池，水质优良', '10:00:00', '21:00:00', 40.00, 1, NOW())," +
                 "('东单体育中心足球场', '东单北大街', '市中心稀缺灯光球场，人造草皮', '08:00:00', '23:00:00', 300.00, 1, NOW())," +
                 "('星牌台球俱乐部', '朝阳大悦城8F', '职业比赛用台，环境优雅', '10:00:00', '24:00:00', 80.00, 1, NOW())," +
                 "('国球乒乓球馆', '海淀体育中心', '红双喜专业球台，地胶防滑', '09:00:00', '22:00:00', 50.00, 1, NOW())");
                 
             // Insert courts
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '1号场', '羽毛球', 1, NOW() FROM venue WHERE name='奥体中心羽毛球馆'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '2号场', '羽毛球', 1, NOW() FROM venue WHERE name='奥体中心羽毛球馆'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, 'VIP场', '篮球', 1, NOW() FROM venue WHERE name='朝阳公园篮球中心'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '中心球场', '网球', 1, NOW() FROM venue WHERE name='国家网球中心'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '斯诺克1号台', '台球', 1, NOW() FROM venue WHERE name='星牌台球俱乐部'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '中式八球A台', '台球', 1, NOW() FROM venue WHERE name='星牌台球俱乐部'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '1号球台', '乒乓球', 1, NOW() FROM venue WHERE name='国球乒乓球馆'");
             jdbcTemplate.execute("INSERT INTO court (venue_id, name, type, status, created_at) SELECT id, '2号球台', '乒乓球', 1, NOW() FROM venue WHERE name='国球乒乓球馆'");
        }

        // Check Coaches
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM coach", Integer.class) == 0) {
          System.out.println("Coaches missing, inserting default coaches...");
          jdbcTemplate.execute("INSERT INTO coach (name, title, bio, price, rating, created_at) VALUES " +
              "('李教练', '高级羽毛球教练', '前省队退役，10年教龄', 300.00, 4.9, NOW())," +
              "('张教练', '资深篮球教练', '专注于青少年体能训练', 200.00, 4.8, NOW())," +
              "('王教练', 'ITF认证网球教练', '全英文教学', 400.00, 5.0, NOW())");
        }

        // Check Goods
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM goods", Integer.class) == 0) {
          System.out.println("Goods missing, inserting default goods...");
          jdbcTemplate.execute(
              "INSERT INTO goods (name, description, price, stock, category, cover, status, created_at) VALUES " +
                  "('尤尼克斯羽毛球拍', '天斧100ZZ', 1200.00, 50, '器材', '/images/goods/badmition.jpg', 1, NOW())," +
                  "('斯伯丁篮球', 'NBA比赛用球', 300.00, 100, '器材', '/images/goods/basketball.jpg', 1, NOW())," +
                  "('威尔胜网球', '澳网公开赛用球', 50.00, 200, '耗材', '/images/goods/tennis.jpg', 1, NOW())");
        }

        // Check Courses
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM course", Integer.class) == 0) {
          System.out.println("Courses missing, inserting default courses...");
          jdbcTemplate
              .execute("INSERT INTO course (title, cover, price, coach_name, `desc`, video_url, created_at) VALUES " +
                  "('羽毛球入门教程', '/images/coach/badmintonA.jpg', 0.00, '李教练', '零基础快速上手', '/video/course1.mp4', NOW())," +
                  "('篮球运球技巧', '/images/coach/basketballA.jpg', 0.00, '张教练', '提高控球能力', '/video/course1.mp4', NOW())," +
                  "('网球正手击球', '/images/coach/tennisA.jpg', 50.00, '王教练', '强力正手教学', '/video/course1.mp4', NOW())");
        }

        // Check Competitions
        if (jdbcTemplate.queryForObject("SELECT COUNT(*) FROM competition", Integer.class) == 0) {
          System.out.println("Competitions missing, inserting default competitions...");
          jdbcTemplate.execute(
              "INSERT INTO competition (title, description, start_time, end_time, location, status, cover, created_at) VALUES "
                  +
                  "('2025春季羽毛球公开赛', '全校范围内的羽毛球盛会，欢迎报名', '2025-05-01 09:00:00', '2025-05-03 18:00:00', '奥体中心羽毛球馆', 'UPCOMING', '/images/gymnasium/tabletennis.jpg', NOW()),"
                  +
                  "('3V3篮球挑战赛', '热血街头，等你来战', '2025-06-10 14:00:00', '2025-06-10 20:00:00', '朝阳公园篮球中心', 'UPCOMING', '/images/gymnasium/basketball.jpg', NOW())");
        }

        System.out.println("Data updated successfully from sql scripts");

        // Init Admin User
        User admin = userService.findByUsername("admin");
        if (admin == null) {
          admin = new User();
          admin.setUsername("admin");
          admin.setPasswordHash(passwordEncoder.encode("admin123"));
          admin.setRole("ROLE_ADMIN");
          admin.setStatus(1);
          userService.save(admin);
          System.out.println("Created default admin user: admin / admin123");
        } else {
          // Ensure admin has correct role and status
          boolean changed = false;
          if (!"ROLE_ADMIN".equals(admin.getRole())) {
            admin.setRole("ROLE_ADMIN");
            changed = true;
          }
          if (admin.getStatus() == null || admin.getStatus() != 1) {
            admin.setStatus(1);
            changed = true;
          }
          // Reset password to ensure access
          if (!passwordEncoder.matches("admin123", admin.getPasswordHash())) {
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            changed = true;
            System.out.println("Reset admin password to admin123");
          }

          if (changed) {
            userService.updateById(admin);
            System.out.println("Updated admin user role/status");
          }
        }

        // Init Normal User
        if (userService.findByUsername("client1") == null) {
          User client = new User();
          client.setUsername("client1");
          client.setPasswordHash(passwordEncoder.encode("Passw0rd!"));
          client.setRole("ROLE_USER");
          client.setStatus(1);
          userService.save(client);
          System.out.println("Created default client user: client1 / Passw0rd!");
        }

        // Print current goods cover to verify
        jdbcTemplate.query("SELECT name, cover FROM goods", (rs, rowNum) -> {
          System.out.println("Goods: " + rs.getString("name") + ", Cover: " + rs.getString("cover"));
          return null;
        });

      } catch (Exception e) {
        System.err.println("Failed to execute data scripts: " + e.getMessage());
        e.printStackTrace();
      }
    };
  }

  private void runScript(JdbcTemplate jdbcTemplate, ClassPathResource resource) throws Exception {
    InputStreamReader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
    String sql = FileCopyUtils.copyToString(reader);

    String[] statements = sql.split(";");
    for (String statement : statements) {
      if (statement.trim().length() > 0) {
        jdbcTemplate.execute(statement);
      }
    }
  }
}
