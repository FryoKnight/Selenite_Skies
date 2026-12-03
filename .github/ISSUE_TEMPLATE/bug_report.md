name: Issue Report
description: Report something that isn't working correctly in Selenite Skies.
title: "[Issue]: "
labels:
  - issue

body:
  - type: checkboxes
    id: existing-issues
    attributes:
      label: Before submitting
      options:
        - label: I have checked existing issues to make sure this hasn't already been reported.
          required: true

  - type: input
    id: mod-version
    attributes:
      label: Selenite Skies Version
      description: Which version of Selenite Skies are you using?
      placeholder: "Example: 1.0.0"
    validations:
      required: true

  - type: input
    id: neoforge-version
    attributes:
      label: NeoForge Version
      placeholder: "Example: 21.1.262"
    validations:
      required: true

  - type: dropdown
    id: environment
    attributes:
      label: Environment
      description: Where did you encounter this issue?
      options:
        - Singleplayer
        - Dedicated Server
        - Both
    validations:
      required: true

  - type: textarea
    id: description
    attributes:
      label: Describe the Issue
      description: Explain what happened and what went wrong.
      placeholder: Describe the issue here...
    validations:
      required: true

  - type: textarea
    id: reproduction
    attributes:
      label: Steps to Reproduce
      description: Provide the steps needed to reproduce the issue.
      placeholder: |
        1. Load into a world...
        2. Configure...
        3. Perform...
        4. Observe the issue...
    validations:
      required: true

  - type: textarea
    id: expected
    attributes:
      label: Expected Behavior
      description: What did you expect to happen instead?
    validations:
      required: false

  - type: textarea
    id: additional-mods
    attributes:
      label: Other Mods and Modpacks
      description: |
        Are you using other mods or a modpack?
        Please list anything that might be relevant.
    validations:
      required: false

  - type: textarea
    id: logs
    attributes:
      label: Logs and Crash Reports
      description: |
        Attach your latest.log or crash report if available.
        You can drag and drop files into this field.
        Please remove any personal information before uploading.
      placeholder: Paste relevant log information here, or attach a file.
    validations:
      required: false
