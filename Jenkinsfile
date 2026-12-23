// Declarative pipeline for a local or hosted Jenkins. Tools: a JDK 21 named "jdk21" and a Maven
// named "maven3" in Global Tool Configuration, or run on an agent that has them on PATH (the
// portable toolchain in Tools/ works: set JAVA_HOME/MAVEN_HOME as node environment variables).
pipeline {
  agent any

  // Nightly regression on weekdays (07:00 IST); manual builds keep the parameters below.
  triggers {
    cron('H 1 * * 1-5')
  }

  options {
    timestamps()
    buildDiscarder(logRotator(numToKeepStr: '20'))
    timeout(time: 45, unit: 'MINUTES')
  }

  parameters {
    choice(name: 'SUITE', choices: ['smoke', 'regression', 'payments', 'captcha', 'crossbrowser', 'bdd'], description: 'TestNG suite under src/test/resources/suites')
    choice(name: 'ENV', choices: ['qa', 'dev', 'prod'], description: 'config/<env>.properties (dev = with-bugs twin)')
    choice(name: 'BROWSER', choices: ['chrome', 'edge', 'firefox'], description: 'Ignored by the crossbrowser suite, which sets its own')
    booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Headless browsers (always true on a build agent without a display)')
    string(name: 'RETRY', defaultValue: '1', description: 'Retries per failed test (RetryAnalyzer)')
    booleanParam(name: 'GRID', defaultValue: false, description: 'Run on the Selenium Grid from docker/docker-compose.grid.yml')
  }

  environment {
    MAVEN_OPTS = '-Dmaven.repo.local=.m2 -Djava.awt.headless=true'
  }

  stages {
    stage('Checkout') {
      steps { checkout scm }
    }

    stage('Static checks') {
      steps {
        script { mvnw('-q -DskipTests verify') }   // spotless:check + checkstyle + compile
      }
    }

    stage('Grid up') {
      when { expression { params.GRID } }
      steps { bat 'docker compose -f docker/docker-compose.grid.yml up -d --wait' }
    }

    stage('UI tests') {
      steps {
        script {
          // a timer-started build runs the full regression, whatever the SUITE default is
          def timer = currentBuild.getBuildCauses('hudson.triggers.TimerTrigger$TimerTriggerCause')
          def suite = timer ? 'regression' : params.SUITE
          mvnw("verify -Dsuite=${suite} -Denv=${params.ENV} -Dbrowser=${params.BROWSER} " +
               "-Dheadless=${params.HEADLESS} -Dretry=${params.RETRY} -Dgrid=${params.GRID}")
        }
      }
    }
  }

  post {
    always {
      junit allowEmptyResults: true, testResults: 'target/surefire-reports/junitreports/*.xml, target/surefire-reports/TEST-*.xml'
      archiveArtifacts artifacts: 'target/reports/**, target/screenshots/**, target/ledger/**, logs/**', allowEmptyArchive: true, fingerprint: false
      publishHTML(target: [reportDir: 'target/reports', reportFiles: 'extent-*.html', reportName: 'Extent report', keepAll: true, allowMissing: true, alwaysLinkToLastBuild: true])
      script { if (params.GRID) { bat 'docker compose -f docker/docker-compose.grid.yml down' } }
    }
    failure {
      echo "Suite ${params.SUITE} failed on ${params.ENV}/${params.BROWSER}. Open the Extent report for screenshots and URLs at failure."
    }
  }
}

// Maven Wrapper on Windows and Unix agents alike.
def mvnw(String args) {
  if (isUnix()) {
    sh "./mvnw ${args}"
  } else {
    bat "mvnw.cmd ${args}"
  }
}
