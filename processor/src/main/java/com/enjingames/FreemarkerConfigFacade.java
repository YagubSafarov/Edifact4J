package com.enjingames;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import java.io.IOException;

/**
 * Facade for configuring and accessing FreeMarker templates.
 */
public class FreemarkerConfigFacade {

  private final Configuration config;

  /**
   * Creates a new {@code FreemarkerConfigFacade} instance with default configuration.
   */
  public FreemarkerConfigFacade() {
    config = new Configuration(Configuration.VERSION_2_3_32);
    config.setClassForTemplateLoading(this.getClass(), "/templates");
    config.setDefaultEncoding("UTF-8");
    config.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    config.setLogTemplateExceptions(false);
    config.setWrapUncheckedExceptions(true);
  }

  /**
   * Retrieves a FreeMarker template by its name.
   *
   * @param name the name of the template file to load, relative to "/templates"
   * @return the loaded {@link Template} instance
   * @throws IOException if the template cannot be found or loaded
   */
  public Template getTemplate(String name) throws IOException {
    return config.getTemplate(name);
  }
}
