package com.myapp.english

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CourseLogicTest {
    @Test fun allStagesHaveLessons(){CourseContent.levels.forEach{level->assertTrue(CourseContent.lessons.any{it.level==level})}}
    @Test fun everyQuestionHasValidAnswer(){CourseContent.lessons.flatMap{it.questions}.forEach{q->assertTrue(q.answer in q.options.indices);assertEquals(3,q.options.size)}}
    @Test fun dictionaryIdsAreUnique(){assertEquals(CourseContent.words.size,CourseContent.words.map{it.id}.toSet().size)}
    @Test fun reviewIntervalsIncrease(){assertEquals(0L,ReviewScheduler.intervalDays(0));assertEquals(1L,ReviewScheduler.intervalDays(1));assertEquals(3L,ReviewScheduler.intervalDays(2));assertEquals(7L,ReviewScheduler.intervalDays(3));assertEquals(14L,ReviewScheduler.intervalDays(4));assertEquals(30L,ReviewScheduler.intervalDays(5))}
    @Test fun reviewDueUsesElapsedDays(){val today=LocalDate.of(2027,1,1);assertTrue(ReviewScheduler.due(null,0,today));assertFalse(ReviewScheduler.due(today,1,today));assertTrue(ReviewScheduler.due(today.minusDays(1),1,today))}
}
