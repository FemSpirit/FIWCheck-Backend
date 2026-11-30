package FemSpirit.fiwcheckbackend.stupo.seeder;

import FemSpirit.fiwcheckbackend.stupo.entity.Stupo;
import FemSpirit.fiwcheckbackend.stupo.repository.StupoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(1)
public class StupoSeeder implements CommandLineRunner
{
    private final StupoRepository stupoRepository;

    public StupoSeeder(StupoRepository stupoRepository)
    {
        this.stupoRepository = stupoRepository;
    }

    @Override
    public void run(String... args)
    {
        List<Integer> defaultStupos = List.of(2024, 2014);

        for (Integer stupoGueltigAb : defaultStupos)
        {
            if (stupoRepository.findByGueltigAb(stupoGueltigAb).isEmpty())
            {
                Stupo stupo = new Stupo();

                stupo.setGueltigAb(stupoGueltigAb);
                stupoRepository.save(stupo);
            }
        }

    }
}