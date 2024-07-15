package uk.gov.justice.maven.rules;


import org.apache.maven.enforcer.rule.api.EnforcerRule;
import org.apache.maven.enforcer.rule.api.EnforcerRuleException;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import uk.gov.justice.maven.rules.service.*;

import static java.lang.String.format;

public class RequireLatestServiceParentVersionRule implements EnforcerRule {

    private final DependencyVersionCheckingService dependencyVersionCheckingService;
    private final ArtifactFinderFactory artifactFinderFactory;

    public RequireLatestServiceParentVersionRule() {
        this(new DependencyVersionCheckingService(new VersionValidator()), new ArtifactFinderFactory());
    }

    RequireLatestServiceParentVersionRule(final DependencyVersionCheckingService dependencyVersionCheckingService,
                                     final ArtifactFinderFactory artifactFinderFactory) {
        this.dependencyVersionCheckingService = dependencyVersionCheckingService;
        this.artifactFinderFactory = artifactFinderFactory;
    }


    @Override
    public void execute(final EnforcerRuleHelper helper) throws EnforcerRuleException {
        try {
            final MavenProject mavenProject = (MavenProject) helper.evaluate("${project}");
            final Log log = helper.getLog();
            final ArtifactFinder artifactFinder = artifactFinderFactory.artifactFinderFrom(helper);

            dependencyVersionCheckingService.checkServiceParentPomVersionMismatches(mavenProject,artifactFinder,log);

        } catch (final RuleException e) {
            throw new EnforcerRuleException(format("%s, %s", e.getMessage(), e.getError()));
        } catch (final Exception e) {
            throw new EnforcerRuleException(e.getMessage());
        }
    }

    @Override
    public boolean isCacheable() {
        return false;
    }

    @Override
    public boolean isResultValid(EnforcerRule arg0) {
        return false;
    }

    @Override
    public String getCacheId() {
        return "";
    }
}