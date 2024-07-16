package uk.gov.justice.maven.rules;


import org.apache.maven.enforcer.rule.api.EnforcerRule;
import org.apache.maven.enforcer.rule.api.EnforcerRuleException;
import org.apache.maven.enforcer.rule.api.EnforcerRuleHelper;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import uk.gov.justice.maven.rules.service.*;

import java.util.List;

import static java.lang.String.format;

public class RequireLatestDependencyVersionRule implements EnforcerRule {

    private final DependencyVersionCheckingService dependencyVersionCheckingService;
    private final ArtifactFinderFactory artifactFinderFactory;
    private List<String> artifactIds;

    public RequireLatestDependencyVersionRule() {
        this(new DependencyVersionCheckingService(new VersionValidator()), new ArtifactFinderFactory());
    }

    RequireLatestDependencyVersionRule(final DependencyVersionCheckingService dependencyVersionCheckingService,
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

            dependencyVersionCheckingService.checkDependenciesVersionMismatches(mavenProject,artifactFinder, artifactIds,log);

        } catch (final RuleException e) {
            throw new EnforcerRuleException(format("%s, %s", e.getMessage(), e.getError()));
        } catch (final Exception e) {
            throw new EnforcerRuleException(e.getMessage());
        }
    }

    public void setArtifactIds(final List<String> artifactIds) {
        this.artifactIds = artifactIds;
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