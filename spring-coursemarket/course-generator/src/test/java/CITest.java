import start.GeneratorApplication;
import start.Generator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = GeneratorApplication.class)
public class CITest {

    @Autowired
    private Generator generator;
    @Test
    public void generate() {
        generator.generate("course_base");
        generator.generate("course_category");
        generator.generate("course_market");
        generator.generate("course_publish");
        generator.generate("course_publish_pre");
        generator.generate("course_teacher");
        generator.generate("teachplan");
        generator.generate("teachplan_media");
       
    }
}
