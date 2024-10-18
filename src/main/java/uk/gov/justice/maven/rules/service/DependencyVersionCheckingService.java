package uk.gov.justice.maven.rules.service;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.model.Dependency;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DependencyVersionCheckingService {

    private final VersionValidator versionValidator;

    public DependencyVersionCheckingService(VersionValidator versionValidator) {
        this.versionValidator = versionValidator;
    }

    public void checkDependenciesVersionMismatches(final MavenProject mavenProject,
                                                   final ArtifactFinder artifactFinder,
                                                   final List<String> artifactsIdsToVerify,
                                                   final Log log) {
        final List<Error> errors = new ArrayList<>();

        mavenProject.getDependencies().stream()
                .filter(dependency -> artifactsIdsToVerify.contains(dependency.getArtifactId()))
                .forEach(dependencyToVerify -> compareWithLatestReleasedVersionAndBuildError(dependencyToVerify, artifactFinder, log)
                                .ifPresent(errors::add));

        if (!errors.isEmpty()) {
            throw new RuleException("Rule has failed as found higher released versions of dependencies:\n", errors);
        }
    }

    public void checkServiceParentPomVersionMismatches(final MavenProject mavenProject,
                                       final ArtifactFinder artifactFinder,
                                       final Log log) {

        final List<Error> errors = new ArrayList<>();

        Optional.ofNullable(mavenProject.getParentArtifact())
                .filter(pa -> pa.getArtifactId().equals("service-parent-pom"))
                .flatMap(pa -> compareWithLatestMajorMinorReleasedVersionAndBuildError(toDependency(pa), artifactFinder, log))
                .ifPresent(errors::add);

        if (!errors.isEmpty()) {
            throw new RuleException("Rule has failed as found higher released version of service-parent-pom:\n", errors);
        }
    }

    private Dependency toDependency(final Artifact artifact) {
        Dependency dependency = new Dependency();
        dependency.setArtifactId(artifact.getArtifactId());
        dependency.setGroupId(artifact.getGroupId());
        dependency.setVersion(artifact.getVersion());
        dependency.setScope(artifact.getScope());
        dependency.setType(artifact.getType());
        dependency.setClassifier(artifact.getClassifier());
        return dependency;
    }

    private Optional<Error> compareWithLatestReleasedVersionAndBuildError(final Dependency dependencyToVerify,
                                                                          final ArtifactFinder artifactFinder,
                                                                          final Log log) {
        log.info("verifying " + dependencyToVerify.toString());

        return artifactFinder.latestArtifactOf(dependencyToVerify)
                .filter(versionValidator.isLastReleaseVersionGreaterThanVersionOf(dependencyToVerify)::apply)
                .map(lastReleasedArtifact -> new Error(dependencyToVerify, lastReleasedArtifact.getVersion()));
    }

    private Optional<Error> compareWithLatestMajorMinorReleasedVersionAndBuildError(final Dependency dependencyToVerify,
                                                                          final ArtifactFinder artifactFinder,
                                                                          final Log log) {
        log.info("verifying " + dependencyToVerify.toString());

        return artifactFinder.latestArtifactOf(dependencyToVerify)
                .filter(versionValidator.isLastReleaseMajorMinorVersionGreaterThanMajorMinorVersionOf(dependencyToVerify)::apply)
                .map(lastReleasedArtifact -> new Error(dependencyToVerify, lastReleasedArtifact.getVersion()));
    }
}
