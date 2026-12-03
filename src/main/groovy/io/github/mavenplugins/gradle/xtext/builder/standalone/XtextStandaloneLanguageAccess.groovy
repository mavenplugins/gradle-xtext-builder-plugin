package io.github.mavenplugins.gradle.xtext.builder.standalone

import groovy.transform.CompileStatic
import io.github.mavenplugins.gradle.xtext.generator.XtextStandaloneFileSystemAccess
import org.eclipse.xtext.builder.standalone.LanguageAccess
import org.eclipse.xtext.generator.JavaIoFileSystemAccess
import org.eclipse.xtext.generator.OutputConfiguration
import org.eclipse.xtext.resource.IResourceServiceProvider
import org.gradle.api.logging.Logger

/**
 * Inherit from original {@link LanguageAccess} to replace creation of original {@link JavaIoFileSystemAccess}
 * instances by adequate {@link XtextStandaloneFileSystemAccess} instances.
 */
@CompileStatic
class XtextStandaloneLanguageAccess extends LanguageAccess {

    private final Logger logger

    XtextStandaloneLanguageAccess(Set<OutputConfiguration> outputConfigurations,
                                  IResourceServiceProvider resourceServiceProvider,
                                  boolean linksAgainstJava,
                                  Logger logger) {
        super(outputConfigurations, resourceServiceProvider, linksAgainstJava)
        this.logger = logger
    }

    @Override
    JavaIoFileSystemAccess createFileSystemAccess(File baseDir) {
        JavaIoFileSystemAccess originalFsa = super.createFileSystemAccess(baseDir)
        XtextStandaloneFileSystemAccess fsa = resourceServiceProvider.get(XtextStandaloneFileSystemAccess.class)
        fsa.logger = logger
        fsa.outputConfigurations = originalFsa.outputConfigurations
        return fsa
    }

    @Override
    protected String resolveToBaseDir(final String directory, File baseDir) {
        if (directory == null) {
            return null
        }
        return super.resolveToBaseDir(directory, baseDir)
    }

}
