package io.github.mavenplugins.gradle.xtext.builder.standalone

import groovy.transform.CompileStatic
import org.eclipse.xtext.builder.standalone.ILanguageConfiguration
import org.eclipse.xtext.builder.standalone.LanguageAccess
import org.eclipse.xtext.builder.standalone.LanguageAccessFactory
import org.gradle.api.logging.Logger

/**
 * Inherit from original {@link LanguageAccessFactory} to replace original {@link LanguageAccess}
 * instances by adequate {@link XtextStandaloneLanguageAccess} instances.
 */
@CompileStatic
class XtextStandaloneLanguageAccessFactory extends LanguageAccessFactory {

    private final Logger logger

    XtextStandaloneLanguageAccessFactory(Logger logger) {
        this.logger = logger
    }

    @Override
    public Map<String, LanguageAccess> createLanguageAccess(List<? extends ILanguageConfiguration> languageConfigs, ClassLoader compilerClassLoder) {
        Map<String, LanguageAccess> result = new HashMap<String, LanguageAccess>()
        Map<String, LanguageAccess> original = super.createLanguageAccess(languageConfigs, compilerClassLoder)
        for (String fileExtension : original.keySet()) {
            LanguageAccess languageAccess = original.get(fileExtension)
            result.put(fileExtension, new XtextStandaloneLanguageAccess(languageAccess.configuredOutputConfigs,
                    languageAccess.resourceServiceProvider,
                    languageAccess.linksAgainstJava,
                    logger))
        }
        return result
    }

}
