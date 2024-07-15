package uk.gov.justice.maven.rules.service;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.model.Dependency;

import java.util.Comparator;
import java.util.function.Function;

import static java.util.Comparator.comparing;

public class VersionValidator {

    private static final Comparator<String> VERSION_COMPARATOR = comparing(DefaultArtifactVersion::new);

    Function<Artifact, Boolean> isLastReleaseVersionGreaterThanVersionOf(final Dependency dependency) {

        return (latestReleasedArtifact) -> {

            final String latestReleasedVersion = latestReleasedArtifact.getVersion();
            final String currentVersion = dependency.getVersion();

            return VERSION_COMPARATOR.compare(latestReleasedVersion, currentVersion) > 0;
        };
    }
}
