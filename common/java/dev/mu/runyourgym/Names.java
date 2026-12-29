package dev.mu.runyourgym;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Nome e genero dos desafiantes. O genero segue o treinador do RCT (classe ou primeiro nome no id). */
final class Names {
    static final List<String> FEMALE = words("Ada Aiko Alba Alma Amara Amelia Ana Anika Anya Aria Astrid Aurora Ayla Beatriz Bianca Bruna "
            + "Camila Carina Cecilia Chiara Clara Cora Dafne Dalia Daria Diana Dora Edith Elena Elisa Elsa Emma "
            + "Erin Esme Eva Fabiola Fatima Fiona Flora Freya Gaia Gemma Gina Gloria Greta Hana Helena Hilda "
            + "Ida Ines Ingrid Irina Iris Isabel Isadora Ivy Jade Joana Judith Julia Juno Kaia Kamila Karen "
            + "Keiko Lara Laura Leila Lena Leonor Lia Lidia Liliana Lina Livia Lola Lorena Lotte Lucia Luisa "
            + "Luna Lyra Maite Malu Mara Marina Marta Matilda Maya Mei Melina Mila Mina Mira Nadia Naomi "
            + "Natalia Nayara Nina Noa Noemi Nora Nuria Odette Olga Olivia Paloma Paola Pilar Priya Rafaela "
            + "Raquel Renata Rina Rita Romina Rosa Rosalie Ruby Sabine Sakura Salma Samara Sara Selma Serena "
            + "Silvia Sofia Sonia Stella Suki Talia Tamara Tania Tessa Thais Tilda Uma Valentina Vera Victoria "
            + "Vilma Violeta Vivian Wanda Ximena Yara Yasmin Yumi Zara Zelda Zoe Zuri");
    static final List<String> MALE = words("Abel Adam Adrian Akira Alan Aldo Alex Alonso Amir Andre Anton Arthur Aron Augusto Axel Bastian "
            + "Benicio Benjamin Bento Bernardo Bjorn Boris Breno Bruno Caio Carlos Cassio Cesar Claudio "
            + "Cristian Dante Dario Davi David Diego Dimas Dino Edgar Eduardo Elias Emil Enrico Enzo Erik "
            + "Ernesto Ethan Fabio Felipe Felix Fernando Filipe Franco Gabriel Gael George Gil Giovani Gregor "
            + "Guido Gustavo Hans Heitor Henrique Hiro Hugo Ian Igor Ilan Isaac Ivan Jairo Jan Javier Joao "
            + "Joaquim Jonas Jorge Jose Juan Julian Kai Kaito Karim Kenji Klaus Lars Lauro Leandro Leon "
            + "Leonardo Liam Lino Lorenzo Luan Lucas Luciano Luigi Magnus Manuel Marcelo Marco Mario Martin "
            + "Mateo Matias Mauro Max Micael Miguel Milan Milo Murilo Nathan Nelson Nico Nilo Noah Nuno Olavo "
            + "Omar Orlando Oscar Otavio Otto Pablo Paulo Pedro Pietro Rafael Ramon Raul Renan Renato Ren "
            + "Ricardo Rodrigo Rolf Romeo Ruben Rui Samir Samuel Santiago Saulo Sergio Silas Simon Stefan Taro "
            + "Teo Thiago Thomas Tiago Tobias Tomas Ulisses Valter Vasco Vicente Victor Vinicius Vitor Wagner "
            + "Walter Wesley Yago Yan Yuri Yuto Zeca Zeno");
    private static final Set<String> FEMALE_CLASSES = Set.copyOf(words("aroma_lady battle_girl beauty channeler cowgirl crush_girl lady lass madame parasol picnicker "
            + "swimmerf waitress"));
    private static final Set<String> MALE_CLASSES = Set.copyOf(words("biker black_belt bug_catcher burglar camper cue_ball fisher fisherman gentleman hiker juggler "
            + "pokemaniac rich_boy roughneck ruin_maniac sailor super_nerd swimmerm youngster"));
    // Duplas numa skin so: sem genero definido, ficam de fora.
    private static final Set<String> PAIRS = Set.copyOf(words("cool_couple crush_kin double_team interviewers ranchers sis_and_bro twins young_couple"));
    private static final Set<String> FEMALE_IDS = Set.copyOf(words("abigail agatha agathare alexa alexandra alexis ali alice alicia alison alize allison alma alyssa "
            + "amanda amara amber amira andrea angela angelica ann anne annie anya arabella ariana ashlee "
            + "aubree audrey austina autumn ava becky bernie beth bethany blythe breanna brenda brenna briana "
            + "brianna bridget brittney brooke caitlin caitlyn candice carly carol caroline cassandra cassidy "
            + "catherine celia celina chelsea chelsey cheryl cheyenne christine claire clarice connie cyndy "
            + "cynthia daisy dalia dana danielle dawn deanna denise desiree destiny diana dominique edna "
            + "elizabeth emilia emma erica erika eve fantina felicia gabriella gabrielle gardenia geneva gia "
            + "gillian grace gwen haley hana hannah harley heidi helen holly hope irene iris isabelle jacki "
            + "jaclyn jamie jan janae janet janice janny jasmin jasmine jen jenna jennifer jes jessica jo joana "
            + "joanna jocelyn jody joy julia julie kaitlin kaitlyn karina kassandra katelyn katherine kati kay "
            + "kayla kaylee kelsey kendra kia kindra kiri krista krystal kylie laura laurel lauren lea leaf "
            + "leah leslie lexie lia lil lily lindsay lindsey lisa liv liz lola lorelei lori lydia mackenzie "
            + "madeline madison mallory marcy maria mariah mariel marley martha mary maxima may maya maylene "
            + "meagan meg megan meghan melissa meredith mia miah michelle mikayla mira miranda miriam mirskle "
            + "missy misty miu molly monique mya mymo nancy naomi natalie natasha nicola nicole nikki nora nya "
            + "olivia paige pat patricia paula penny portia rachael rachel ravonna rayna rebecca rebekah reena "
            + "reina reli robin rodette rose roxy ruth sabrina sally samantha sammy sandra sarah savannah "
            + "selphy shannon sharon shea sheila shelley shelly shirley siena sofia sophia stacy sue susie "
            + "sydney tamia tammy tanya tasha taylor teri terri tessy tia tiera tiffany tina tisha tori "
            + "valencia valerie vanessa violet vivian whitney yazmin mel"));

    private static List<String> words(String text) {
        return Arrays.asList(text.split(" "));
    }

    /** 'F', 'M' ou 0 quando o id nao diz (duplas e capangas sem nome). */
    static char gender(String trainerId) {
        String base = "_" + trainerId.replaceAll("_(m[0-9a-f]{3}|[0-9a-f]{4})$", "") + "_";
        if (PAIRS.stream().anyMatch(c -> base.startsWith("_" + c + "_"))) return 0;
        if (FEMALE_CLASSES.stream().anyMatch(c -> base.startsWith("_" + c + "_"))) return 'F';
        if (MALE_CLASSES.stream().anyMatch(c -> base.startsWith("_" + c + "_"))) return 'M';
        if (base.endsWith("_grunt_") || base.endsWith("_goon_") || base.startsWith("_team_")) return 0;
        return Arrays.stream(base.split("_")).anyMatch(FEMALE_IDS::contains) ? 'F' : 'M';
    }

    /** Um nome ainda nao usado; quando todos ja sairam, recomeca (limpa os daquele genero em used). */
    static String pick(char gender, Set<String> used, Random random) {
        List<String> all = gender == 'F' ? FEMALE : MALE;
        List<String> free = all.stream().filter(n -> !used.contains(n)).toList();
        if (free.isEmpty()) {
            used.removeAll(all);
            free = all;
        }
        String name = free.get(random.nextInt(free.size()));
        used.add(name);
        return name;
    }
}
