package ru.services.db.random;

import com.github.javafaker.Faker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.data.DAO.auth.Role;
import ru.data.DAO.auth.User;
import ru.data.DAO.school.Group;
import ru.data.DAO.school.School;
import ru.data.reps.auth.RoleRepository;
import ru.data.reps.auth.UserRepository;
import ru.data.reps.school.GroupRepository;
import ru.security.user.Roles;
import ru.services.db.RandomizeService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RequiredArgsConstructor
@Service
public class RandomizeGroup {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    private final Random random = new Random();
    private final Faker fakerEn = new Faker();
    private final String[] namesGrp = {"А", "Б", "В", "Г", "Д"};

    /** RU: создаёт данные групп и относящиеся к ним данные:
     * учеников, родителей, группа, расписание, оценки, итоговые оценки, домашние задания */
    public List<Group> getRandGroups(School school, String testPassword, RandomizeService randomizeService) {
        final List<Group> groupsPerSch = new ArrayList<>();
        final ArrayList<User> tea = new ArrayList<>(school.getTeachers());
        final int countOfGroups = random.nextInt(3) + 2;
        int i, i1,
            groupIndex = 1,
            letterGroupName = 0,
            maxGrI = random.nextInt(3) + 1;

        for(i = 0; i < countOfGroups; i++) {
            final String nameGrp = groupIndex + namesGrp[letterGroupName];
            if(maxGrI == 0) {
                groupIndex++;
                letterGroupName = 0;
                maxGrI = random.nextInt(4) + 1;
            } else {
                letterGroupName++;
                maxGrI--;
            }
            Group group = groupRepository.saveAndFlush(new Group(nameGrp));

            final int countOfIterationsCreatePeople = random.nextInt(3) + 2;
            for(i1 = 0; i1 < countOfIterationsCreatePeople; i1++) {
                Role roleP = new Role(fakerEn.internet().emailAddress(), school);
                final User userP = randomizeService.getNUser(roleP, Roles.PARENT, testPassword);

                final Role roleK1 = new Role(fakerEn.internet().emailAddress(), school, group);
                roleK1.getParents().add(userP);
                final User userK1 = randomizeService.getNUser(roleK1, Roles.KID, testPassword);

                final Role roleK2 = new Role(fakerEn.internet().emailAddress(), school, group);
                roleK2.getParents().add(userP);
                final User userK2 = randomizeService.getNUser(roleK2, Roles.KID, testPassword);

                group.getKids().add(userK1);
                group.getKids().add(userK2);
                roleP = userP.getRole(Roles.PARENT);
                roleP.getKids().add(userK1);
                roleP.getKids().add(userK2);
                roleRepository.saveAndFlush(roleP);
                userP.setSelKid(userK1.getId());
                userRepository.saveAndFlush(userP);
            }

            group = groupRepository.saveAndFlush(group);
            groupsPerSch.add(group);

            final List<String> nameSubjects = randomizeService.getRandSchedule(school, group, tea);
            randomizeService.getRandomMarkPers(school, group, nameSubjects);
        }
        return groupsPerSch;
    }
}
