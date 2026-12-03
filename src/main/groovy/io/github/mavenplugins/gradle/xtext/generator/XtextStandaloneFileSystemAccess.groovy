package io.github.mavenplugins.gradle.xtext.generator

import groovy.transform.CompileStatic
import io.github.mavenplugins.gradle.xtext.builder.utils.XtextModelUtil
import org.eclipse.xtext.generator.JavaIoFileSystemAccess
import org.eclipse.xtext.util.RuntimeIOException
import org.gradle.api.logging.Logger

/**
 * Inherit from original {@link JavaIoFileSystemAccess} to override methods
 * {@link JavaIoFileSystemAccess#generateFile(String, String, CharSequence)}
 * and {@link JavaIoFileSystemAccess#generateFile(String, String, InputStream)}
 * to skip file generation in case output configuration is disabled.
 */
@CompileStatic
class XtextStandaloneFileSystemAccess extends JavaIoFileSystemAccess {

    private Logger logger

    void setLogger(Logger logger) {
        this.logger = logger
    }

    private boolean isOutputDirectoryDisabled(String fileName, String outputConfigurationName) {
        String outputDirectory = getPathes().get(outputConfigurationName)
        boolean disabled = XtextModelUtil.isOutputDirectoryDisabled(outputDirectory)
        if (disabled) {
            logger?.info("Xtext skipping to write file '${fileName}' since output configuration '${outputConfigurationName}' is disabled.")
        }
        return disabled
    }

    @Override
    void generateFile(String fileName, String outputConfigurationName, CharSequence contents) throws RuntimeIOException {
        if (isOutputDirectoryDisabled(fileName, outputConfigurationName)) {
            // Skip file creation, since output configuration is disabled.
            return
        }
        super.generateFile(fileName, outputConfigurationName, contents)
    }

    @Override
    void generateFile(String fileName, String outputCfgName, InputStream inputStream) throws RuntimeIOException {
        if (isOutputDirectoryDisabled(fileName, outputCfgName)) {
            // Skip file creation, since output configuration is disabled.
            return
        }
        super.generateFile(fileName, outputCfgName, inputStream)
    }

}
