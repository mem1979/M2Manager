package sta.gestion.neucentral.modelo;

import javax.servlet.*;

import org.quartz.*;
import org.quartz.ee.servlet.*;
import org.quartz.impl.*;

public class AutoStartQuartzListener implements ServletContextListener {

    private Scheduler scheduler;

    @Override
    public void contextDestroyed(ServletContextEvent arg0) {

    }

    @Override
    public void contextInitialized(ServletContextEvent ctx) {
        // define the job and tie it to our HelloJob class
        JobDetail job = JobBuilder.newJob(CajaDiaria.class)
                .withIdentity("AutoStartQuartzListener", "group1").build();

      //Set the scheduler timings.
      		Trigger trigger = TriggerBuilder.newTrigger()
      		.withIdentity("cronTrigger", "group1")
      		.withSchedule(CronScheduleBuilder
      		.cronSchedule("0 59 23 ? * MON-FRI")).build();
      		
        // Tell quartz to schedule the job using our trigger

        try {
            scheduler = ((StdSchedulerFactory) ctx.getServletContext()
                    .getAttribute(
                            QuartzInitializerListener.QUARTZ_FACTORY_KEY))
                    .getScheduler();
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException e) {

        
    }
}

}
